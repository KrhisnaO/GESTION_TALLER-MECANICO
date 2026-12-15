# Conexión con Oracle Autonomous Database

El sistema usa la base Oracle Autonomous del grupo en Oracle Cloud (OCI). Se crea un usuario propio para el taller, separado de los esquemas de otros ramos, y la conexión se verifica primero en local y luego desde Azure.

## 1. Crear el usuario TALLER

En la consola de OCI abra la base, entre a **Database Actions > SQL** con el usuario ADMIN y ejecute, reemplazando la clave (mínimo 12 caracteres, con mayúscula, minúscula y número):

```sql
CREATE USER TALLER IDENTIFIED BY "CLAVE_DEL_USUARIO_TALLER";
GRANT CREATE SESSION, CREATE TABLE, CREATE SEQUENCE, CREATE VIEW TO TALLER;
ALTER USER TALLER QUOTA 500M ON DATA;
```

La clave no se escribe en el repositorio: se entrega a la aplicación como variable de entorno.

## 2. Crear el esquema

Conéctese como TALLER (en Database Actions, habilite el usuario para REST desde **Administración > Usuarios de base de datos**, o use SQL Developer con el wallet) y ejecute completo `src/main/resources/db/oracle-schema.sql`. El script crea tablas, claves, restricciones e índices.

## 3. Descargar el wallet

En la página de la base: **Conexión a base de datos > Descargar wallet**, tipo *Wallet de instancia*. Descomprima el archivo en una carpeta fuera del repositorio, por ejemplo `~/oracle/Wallet_taller`. El archivo `tnsnames.ora` contiene los nombres de servicio; use el que termina en `_high`.

La base debe tener el acceso de red en **Acceso seguro desde todas partes**. Las bases Always Free se detienen tras 7 días sin uso: si la conexión falla, revise en la consola que esté en estado *Disponible*.

## 4. Verificar en local

En macOS o Linux, desde la carpeta del proyecto:

```bash
export SPRING_PROFILES_ACTIVE=oracle
export ORACLE_URL='jdbc:oracle:thin:@NOMBRE_high?TNS_ADMIN=/Users/USUARIO/oracle/Wallet_taller'
export ORACLE_USER=TALLER
export ORACLE_PASSWORD='CLAVE_DEL_USUARIO_TALLER'
export TALLER_CLAVE_ENLACES=$(openssl rand -base64 32)
export TALLER_DATOS_DEMO=true
mvn spring-boot:run
```

`TALLER_DATOS_DEMO=true` carga los usuarios, clientes y órdenes de demostración (clave `Taller2026`) solo si la base no tiene usuarios. Para una base sin datos de demostración, omita esa variable y defina `TALLER_ADMIN_PASSWORD`, que crea únicamente el usuario `admin`; no use ambas a la vez, porque la carga de demostración se omite cuando ya existe un usuario. Guarde el valor de `TALLER_CLAVE_ENLACES`: debe ser el mismo en Azure.

La conexión es correcta si el registro de inicio no muestra errores de Hikari y `http://localhost:8080/actuator/health` responde `UP`.

## 5. Consultar con Postman

1. Importe en Postman los tres archivos de la carpeta `postman/`.
2. Seleccione el entorno **Taller Mecánico - local** y escriba la clave del usuario `admin` en la variable `clave` (`Taller2026` si cargó los datos de demostración).
3. Ejecute la colección completa con **Run collection**.

La consulta **Motor y registros de la base** debe responder `"motor": "Oracle"`, el usuario `TALLER` y la cantidad de registros por tabla. Las demás consultas leen órdenes, clientes, inventario e indicadores desde Oracle; las dos últimas comprueban que sin credenciales se responde 401 y que una orden inexistente responde 404.

| Consulta | Ruta |
|---|---|
| Estado de la aplicación | `GET /actuator/health` |
| Motor y registros de la base | `GET /api/base-datos` |
| Órdenes abiertas | `GET /api/ordenes` |
| Detalle de orden con saldo | `GET /api/ordenes/{id}` |
| Buscar clientes | `GET /api/clientes?q=texto` |
| Detalle de cliente | `GET /api/clientes/{id}` |
| Inventario | `GET /api/inventario` |
| Indicadores | `GET /api/indicadores?desde=AAAA-MM-DD&hasta=AAAA-MM-DD` |

Las rutas `/api` son de solo lectura, exigen autenticación básica con un usuario de Administración y no crean sesión.

## 6. Desde Azure

Siga `docs/despliegue-azure.md`. Al terminar, cambie en Postman al entorno **Taller Mecánico - azure**, reemplace `baseUrl` por la dirección pública y vuelva a ejecutar la colección. Guarde capturas del resultado como evidencia para el informe.
