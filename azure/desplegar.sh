#!/usr/bin/env bash
set -euo pipefail

cd "$(dirname "$0")/.."
CONFIG=azure/azure.env
if [[ ! -f $CONFIG ]]; then
  echo "Falta $CONFIG. Copie azure/azure.env.ejemplo como azure/azure.env y complételo." >&2
  exit 1
fi
set -a
source "$CONFIG"
set +a

for variable in REGION GRUPO ACR ALMACEN WALLET_DIR ORACLE_SERVICIO ORACLE_USER ORACLE_PASSWORD CLAVE_ENLACES; do
  if [[ -z ${!variable:-} ]]; then
    echo "La variable $variable está vacía en $CONFIG" >&2
    exit 1
  fi
done
if [[ ! -f $WALLET_DIR/tnsnames.ora ]]; then
  echo "No se encontró tnsnames.ora en $WALLET_DIR" >&2
  exit 1
fi

APP=taller-mecanico
ENTORNO=taller-entorno
VERSION=$(date +%Y%m%d%H%M)
IMAGEN=$ACR.azurecr.io/$APP:$VERSION

paso() { echo; echo "== $1"; }

paso "Verificando sesión de Azure"
az account show --query "{suscripcion:name, usuario:user.name}" -o table

paso "Preparando la extensión y los proveedores de Container Apps"
az extension add --name containerapp --upgrade --only-show-errors
for proveedor in Microsoft.App Microsoft.OperationalInsights Microsoft.ContainerRegistry Microsoft.Storage; do
  az provider register --namespace $proveedor --wait
done

paso "Grupo de recursos"
az group create --name "$GRUPO" --location "$REGION" -o none

paso "Registro de imágenes"
az acr show --name "$ACR" -o none 2>/dev/null \
  || az acr create --resource-group "$GRUPO" --name "$ACR" --sku Basic --admin-enabled true -o none

paso "Compilando la imagen y subiéndola al registro (tarda unos minutos)"
CLAVE_ACR=$(az acr credential show --name "$ACR" --query "passwords[0].value" -o tsv)
mvn -q -B compile jib:build -Djib.to.image="$IMAGEN" \
  -Djib.to.auth.username="$ACR" -Djib.to.auth.password="$CLAVE_ACR"

paso "Almacenamiento para fotos y wallet"
az storage account show --resource-group "$GRUPO" --name "$ALMACEN" -o none 2>/dev/null \
  || az storage account create --resource-group "$GRUPO" --name "$ALMACEN" --location "$REGION" --sku Standard_LRS -o none
CLAVE_ALMACEN=$(az storage account keys list --resource-group "$GRUPO" --account-name "$ALMACEN" --query "[0].value" -o tsv)
for recurso in fotos wallet; do
  az storage share create --account-name "$ALMACEN" --account-key "$CLAVE_ALMACEN" --name "$recurso" -o none
done
az storage file upload-batch --account-name "$ALMACEN" --account-key "$CLAVE_ALMACEN" \
  --destination wallet --source "$WALLET_DIR" -o none

paso "Entorno de Container Apps"
az containerapp env show --resource-group "$GRUPO" --name "$ENTORNO" -o none 2>/dev/null \
  || az containerapp env create --resource-group "$GRUPO" --name "$ENTORNO" --location "$REGION" \
       --environment-mode WorkloadProfiles -o none
az containerapp env storage set --resource-group "$GRUPO" --name "$ENTORNO" --storage-name fotos \
  --azure-file-account-name "$ALMACEN" --azure-file-account-key "$CLAVE_ALMACEN" \
  --azure-file-share-name fotos --access-mode ReadWrite -o none
az containerapp env storage set --resource-group "$GRUPO" --name "$ENTORNO" --storage-name wallet \
  --azure-file-account-name "$ALMACEN" --azure-file-account-key "$CLAVE_ALMACEN" \
  --azure-file-share-name wallet --access-mode ReadOnly -o none

ENTORNO_ID=$(az containerapp env show --resource-group "$GRUPO" --name "$ENTORNO" --query id -o tsv)
DOMINIO=$(az containerapp env show --resource-group "$GRUPO" --name "$ENTORNO" --query properties.defaultDomain -o tsv)
URL=https://$APP.$DOMINIO

paso "Creando o actualizando la aplicación"
DEFINICION=$(mktemp)
chmod 600 "$DEFINICION"
trap 'rm -f "$DEFINICION"' EXIT
export APP IMAGEN URL ENTORNO_ID CLAVE_ACR
python3 azure/definicion.py > "$DEFINICION"

SUSCRIPCION=$(az account show --query id -o tsv)
az rest --method put \
  --url "https://management.azure.com/subscriptions/$SUSCRIPCION/resourceGroups/$GRUPO/providers/Microsoft.App/containerApps/$APP?api-version=2024-03-01" \
  --body @"$DEFINICION" -o none

paso "Esperando que la aplicación responda"
for intento in $(seq 1 60); do
  if curl -fsS "$URL/actuator/health" 2>/dev/null | grep -q UP; then
    echo "Aplicación disponible."
    break
  fi
  if [[ $intento -eq 60 ]]; then
    echo "La aplicación no respondió en 10 minutos. Revise los registros con:" >&2
    echo "  az containerapp logs show --resource-group $GRUPO --name $APP --tail 100" >&2
    exit 1
  fi
  sleep 10
done

echo
echo "Dirección del sistema: $URL"
