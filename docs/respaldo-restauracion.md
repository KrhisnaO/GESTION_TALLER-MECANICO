# Respaldo y restauración (CP29)

Criterio E6: una restauración completa satisfactoria de base de datos y fotos antes de la entrega.

## Qué se respalda

| Elemento | Dónde está | Cómo se respalda |
|---|---|---|
| Base de datos Oracle | Oracle Autonomous Database u otra instancia | Clon o respaldo manual desde la consola de Oracle Cloud; en una instancia propia, Data Pump (`expdp`) |
| Fotos de las órdenes | Azure Files, recurso `fotos` (o carpeta `datos/archivos` en local) | `az storage file download-batch` |
| Clave de cifrado de enlaces | Secreto `clave-enlaces` en Azure y `azure/azure.env` en el equipo | Copia guardada en un lugar seguro fuera del repositorio |

## Respaldo

```bash
CLAVE_ALMACEN=$(az storage account keys list --resource-group rg-taller-mecanico --account-name tallergrupo8fotos --query "[0].value" -o tsv)
mkdir -p respaldo/fotos
az storage file download-batch --account-name tallergrupo8fotos --account-key "$CLAVE_ALMACEN" --source fotos --destination respaldo/fotos
expdp ADMIN@NOMBRE_SERVICIO schemas=TALLER directory=DATA_PUMP_DIR dumpfile=taller.dmp logfile=taller_exp.log
```

En Oracle Autonomous Database puede reemplazarse `expdp` por la opción "Crear clon" o "Crear respaldo manual" de la consola.

## Restauración en un entorno de prueba separado

1. Crear una base de prueba vacía (o un clon) y ejecutar `impdp` con el archivo `taller.dmp`.
2. Copiar la carpeta `respaldo/fotos` en la carpeta de archivos del entorno de prueba (`TALLER_ARCHIVOS`).
3. Iniciar el sistema apuntando a la base y a las fotos de prueba, con la misma `TALLER_CLAVE_ENLACES`.

## Lista de control

| Verificación | Resultado | Evidencia |
|---|---|---|
| Ingreso con los tres perfiles | | |
| Cantidad de órdenes igual a la del respaldo | | |
| Presupuesto de una orden de muestra: versiones y totales | | |
| Pagos y saldo de una orden de muestra | | |
| Fotos visibles en la orden de muestra | | |
| Enlace de cliente vigente abre el portal | | |
| Stock de un repuesto de muestra | | |

Registrar fecha, versión, comandos utilizados y quién ejecutó la restauración.
