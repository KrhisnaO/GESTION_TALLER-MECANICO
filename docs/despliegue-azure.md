# Despliegue en Azure

El sistema se publica como un contenedor en **Azure Container Apps**, con la imagen guardada en **Azure Container Registry**. La base de datos es Oracle (Autonomous Database u otra instancia accesible desde internet) y las fotos se guardan en un recurso compartido de **Azure Files**, para que no se pierdan al reiniciar el contenedor.

```
Navegador (personal del taller y clientes)
        |  HTTPS
        v
Azure Container Apps  --  contenedor taller-mecanico (Spring Boot, puerto 8080)
        |                          |
        |                          +--  Azure Files: /datos/archivos (fotos) y /wallet (wallet de Oracle)
        v
Oracle Database
```

## Requisitos

- Cuenta de Azure con créditos de estudiante.
- Azure CLI instalado (`az --version`) y sesión iniciada con `az login`.
- Base Oracle con el esquema creado (`src/main/resources/db/oracle-schema.sql`) y, si es Autonomous, su wallet descomprimido.

## 1. Variables de trabajo

Ejecute en una terminal Bash (en Windows puede usar Git Bash o Azure Cloud Shell). Cambie `ACR` por un nombre único en minúsculas.

```bash
GRUPO=rg-taller-mecanico
REGION=brazilsouth
ACR=tallergrupo8acr
ENTORNO=taller-entorno
APP=taller-mecanico
ALMACEN=tallergrupo8fotos
```

## 2. Grupo de recursos y registro de imágenes

```bash
az group create --name $GRUPO --location $REGION
az acr create --resource-group $GRUPO --name $ACR --sku Basic --admin-enabled true
az acr build --registry $ACR --image $APP:1.0 .
```

`az acr build` compila la imagen en Azure a partir del `Dockerfile`, por lo que no necesita Docker instalado en su equipo.

## 3. Almacenamiento para fotos y wallet

```bash
az storage account create --resource-group $GRUPO --name $ALMACEN --location $REGION --sku Standard_LRS
CLAVE_ALMACEN=$(az storage account keys list --resource-group $GRUPO --account-name $ALMACEN --query "[0].value" -o tsv)
az storage share create --account-name $ALMACEN --account-key $CLAVE_ALMACEN --name fotos
az storage share create --account-name $ALMACEN --account-key $CLAVE_ALMACEN --name wallet
az storage file upload-batch --account-name $ALMACEN --account-key $CLAVE_ALMACEN --destination wallet --source ./ruta/al/wallet
```

## 4. Entorno de Container Apps

```bash
az containerapp env create --resource-group $GRUPO --name $ENTORNO --location $REGION
az containerapp env storage set --resource-group $GRUPO --name $ENTORNO --storage-name fotos \
  --azure-file-account-name $ALMACEN --azure-file-account-key $CLAVE_ALMACEN --azure-file-share-name fotos --access-mode ReadWrite
az containerapp env storage set --resource-group $GRUPO --name $ENTORNO --storage-name wallet \
  --azure-file-account-name $ALMACEN --azure-file-account-key $CLAVE_ALMACEN --azure-file-share-name wallet --access-mode ReadOnly
```

## 5. Crear la aplicación

Genere la clave de cifrado de enlaces una sola vez y guárdela en un lugar seguro: si cambia, los enlaces ya emitidos dejan de poder mostrarse a recepción.

```bash
CLAVE_ENLACES=$(openssl rand -base64 32)
CLAVE_ACR=$(az acr credential show --name $ACR --query "passwords[0].value" -o tsv)

az containerapp create --resource-group $GRUPO --name $APP --environment $ENTORNO \
  --image $ACR.azurecr.io/$APP:1.0 \
  --registry-server $ACR.azurecr.io --registry-username $ACR --registry-password $CLAVE_ACR \
  --target-port 8080 --ingress external \
  --cpu 1.0 --memory 2.0Gi --min-replicas 1 --max-replicas 1 \
  --secrets oracle-password='CLAVE_ORACLE' admin-password='CLAVE_ADMIN_INICIAL' clave-enlaces="$CLAVE_ENLACES" \
  --env-vars SPRING_PROFILES_ACTIVE=oracle \
    ORACLE_URL='jdbc:oracle:thin:@NOMBRE_SERVICIO_high?TNS_ADMIN=/wallet' \
    ORACLE_USER=ADMIN \
    ORACLE_PASSWORD=secretref:oracle-password \
    TALLER_ADMIN_PASSWORD=secretref:admin-password \
    TALLER_CLAVE_ENLACES=secretref:clave-enlaces \
    TALLER_ARCHIVOS=/datos/archivos
```

## 6. Montar los volúmenes y sondas de salud

Descargue la configuración, agregue los volúmenes y vuelva a aplicarla:

```bash
az containerapp show --resource-group $GRUPO --name $APP -o yaml > app.yaml
```

En `app.yaml`, dentro de `properties.template`, agregue:

```yaml
    volumes:
      - name: fotos
        storageName: fotos
        storageType: AzureFile
      - name: wallet
        storageName: wallet
        storageType: AzureFile
```

y en el contenedor (`properties.template.containers[0]`):

```yaml
      volumeMounts:
        - volumeName: fotos
          mountPath: /datos/archivos
        - volumeName: wallet
          mountPath: /wallet
      probes:
        - type: Liveness
          httpGet:
            path: /actuator/health/liveness
            port: 8080
          initialDelaySeconds: 60
        - type: Readiness
          httpGet:
            path: /actuator/health/readiness
            port: 8080
          initialDelaySeconds: 30
```

```bash
az containerapp update --resource-group $GRUPO --name $APP --yaml app.yaml
```

## 7. Dirección pública

```bash
URL=https://$(az containerapp show --resource-group $GRUPO --name $APP --query properties.configuration.ingress.fqdn -o tsv)
az containerapp update --resource-group $GRUPO --name $APP --set-env-vars TALLER_URL_BASE=$URL
echo $URL
```

Esa dirección es el "link con acceso al sistema" del informe. `TALLER_URL_BASE` debe coincidir con ella para que los enlaces del cliente funcionen.

## 8. Publicar una nueva versión

```bash
az acr build --registry $ACR --image $APP:1.1 .
az containerapp update --resource-group $GRUPO --name $APP --image $ACR.azurecr.io/$APP:1.1
```

## Demostración sin Oracle

Si Oracle aún no está disponible, puede desplegar con `SPRING_PROFILES_ACTIVE=dev`. Usará H2 en memoria con datos de demostración: sirve para mostrar el sistema, pero los datos se pierden en cada reinicio.

## Una sola réplica

La aplicación se ejecuta con una réplica porque la sesión de usuario se guarda en memoria del servidor. Para un taller de una sucursal es suficiente (escenario CP31: cinco usuarios simultáneos). Si en el futuro se requiere balanceo entre varias réplicas, habría que guardar la sesión en un almacén compartido (por ejemplo, Spring Session con Redis) antes de aumentar `--max-replicas`.

## Revisión de costos

Container Apps cobra por uso de CPU y memoria; con una réplica de 1 vCPU y 2 GiB el consumo es bajo. Al terminar la evaluación puede detener la aplicación (`az containerapp update --min-replicas 0`) o eliminar el grupo (`az group delete --name $GRUPO`).
