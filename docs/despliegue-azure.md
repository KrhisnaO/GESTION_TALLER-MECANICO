# Despliegue en Azure

El sistema se publica en Azure Container Apps, que entrega una dirección pública con HTTPS. La imagen se compila en Azure Container Registry, las fotos y el wallet de Oracle se guardan en Azure Files y la base de datos es la Oracle Autonomous del grupo.

```
Navegador (personal del taller y clientes)
        |  HTTPS
        v
Azure Container Apps: taller-mecanico (1 réplica, 1 vCPU, 2 GiB)
        |-- Azure Files "fotos"  -> /datos/archivos
        |-- Azure Files "wallet" -> /wallet (solo lectura)
        v
Oracle Autonomous Database (OCI)
```

## Requisitos

- Suscripción de Azure activa (Azure for Students u otra).
- Azure CLI en el equipo (`az --version`; en macOS `brew install azure-cli`).
- Java 17 y Maven en el equipo.
- Base Oracle Autonomous preparada y verificada en local según `docs/oracle-autonomous.md`.

No se necesita Docker: el complemento Jib de Maven arma la imagen para la arquitectura del servidor (linux/amd64) y la sube directamente al registro. Se usa Jib porque la suscripción de estudiante no permite compilar imágenes dentro de Azure (ACR Tasks).

## Despliegue

1. Inicie sesión con `az login` y confirme la suscripción con `az account show`.
2. Copie `azure/azure.env.ejemplo` como `azure/azure.env` y complete los valores. Ese archivo contiene claves y no se sube al repositorio ni a la imagen.
3. Desde la carpeta del proyecto: `./azure/desplegar.sh`.

El script crea o actualiza el grupo de recursos, el registro de imágenes, el almacenamiento, el entorno y la aplicación con sus secretos, volúmenes y sondas de salud. Al terminar muestra la dirección pública: ese es el link con acceso al sistema del informe y el `baseUrl` del entorno de Postman de Azure.

Las claves de Oracle, de cifrado de enlaces y del registro se guardan como secretos de la aplicación, no como variables visibles. Use la misma clave de cifrado de enlaces con que se verificó la base en local.

Para publicar una nueva versión, vuelva a ejecutar el script.

## Revisar errores

```bash
az containerapp logs show --resource-group rg-taller-mecanico --name taller-mecanico --tail 100
```

| Síntoma | Causa probable |
|---|---|
| `RequestDisallowedByAzure` o `RequestDisallowedByPolicy` al crear recursos | La región no está permitida. La suscripción de Duoc acepta `eastus2`, `northcentralus` y `westus3` (`az policy assignment list --query "[].parameters"`). Borre el grupo creado en otra región antes de reintentar |
| `ExpressEnvironmentResourceNotSupported` al registrar el almacenamiento | El entorno se creó en modo express, que no admite Azure Files. Elimínelo con `az containerapp env delete --resource-group rg-taller-mecanico --name taller-entorno --yes`; el script lo crea de nuevo con `--environment-mode WorkloadProfiles` |
| `already in use` en el registro o el almacenamiento | El nombre ya existe en Azure: cambie `ACR` o `ALMACEN` |
| `ORA-12506`, `ORA-12514` o tiempo de espera en los registros | La base Autonomous está detenida o no permite acceso desde todas partes |
| `ORA-01017` | Usuario o clave de Oracle incorrectos |

## Una sola réplica

La aplicación corre con una réplica porque la sesión de usuario se guarda en memoria. Para un taller de una sucursal es suficiente (escenario CP31: cinco usuarios simultáneos). Para varias réplicas habría que guardar la sesión en un almacén compartido (por ejemplo, Spring Session con Redis).

## Costos

Container Apps cobra por uso de CPU y memoria; con una réplica de 1 vCPU y 2 GiB el consumo es bajo. Mantenga la aplicación activa hasta que el docente la revise. Después puede eliminar todo con `az group delete --name rg-taller-mecanico`.
