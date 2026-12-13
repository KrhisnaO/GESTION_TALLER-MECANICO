# Sistema web de gestión y seguimiento de trabajos de un taller mecánico

Proyecto TSY2201 - Grupo 8. Aplicación Spring Boot con arquitectura monolítica modular por capas (MVC), Oracle, Thymeleaf y Bootstrap.

## Requisitos

- JDK 17 o superior
- Maven 3.9 o superior
- Oracle Database 19c o superior (solo para el perfil `oracle`)

## Ejecutar en modo desarrollo (sin Oracle)

Usa una base H2 en memoria y carga datos ficticios de demostración.

```bash
mvn spring-boot:run
```

Abrir http://localhost:8080. Usuarios de demostración (contraseña `Taller2026`):

| Usuario    | Rol            |
|------------|----------------|
| admin      | Administración |
| recepcion  | Recepción      |
| mecanico1  | Mecánico       |
| mecanico2  | Mecánico       |

Los datos se pierden al detener la aplicación.

## Ejecutar con Oracle

1. Crear el esquema ejecutando `src/main/resources/db/oracle-schema.sql` en SQL Developer.
2. Definir las variables de entorno (las credenciales no se guardan en el repositorio):

```bash
export ORACLE_URL=jdbc:oracle:thin:@localhost:1521/FREEPDB1
export ORACLE_USER=taller
export ORACLE_PASSWORD=********
export TALLER_ADMIN_PASSWORD=********   # crea el usuario "admin" si la tabla USUARIO está vacía
export TALLER_ARCHIVOS=/ruta/protegida/fotos
export TALLER_URL_BASE=http://servidor:8080
```

Para Oracle Autonomous Database con wallet:
`ORACLE_URL=jdbc:oracle:thin:@nombre_high?TNS_ADMIN=/ruta/wallet`

3. Iniciar:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=oracle
```

Variables opcionales: `ORACLE_DDL` (por defecto `update`; usar `validate` cuando el esquema esté estable) y `TALLER_DATOS_DEMO=true` para cargar datos ficticios.

## Pruebas

```bash
mvn test
```

| Clase de prueba   | Casos del Plan de Pruebas |
|-------------------|---------------------------|
| `FlujoOrdenTest`  | CP06, CP08, CP09, CP11, CP12, CP13, CP14, CP15, CP17, CP18, CP20, CP21, CP22, CP24 |
| `PermisosWebTest` | CP02 (rutas por rol), CP17 (enlace inexistente) |
| `RutTest`         | CP04 (validación de RUT) |

CP16 (consumos simultáneos), CP29 (restauración), CP30 (usabilidad) y CP31 (rendimiento con JMeter) se ejecutan de forma manual según el plan.

## Estructura por función

| Paquete        | Función | Responsable |
|----------------|---------|-------------|
| `seguridad`    | F01 Usuarios y permisos | Jerko Zavedra |
| `clientes`     | F02 Clientes y vehículos | Jerko Zavedra |
| `servicios`    | F03 Servicios y tarifas | Jerko Zavedra |
| `ordenes`      | F04 Órdenes, estados, notas y fotos | Joaquin Nahuelpan |
| `presupuestos` | F05 Diagnósticos y presupuestos (versiones y PDF) | Krhisna Oyanedel |
| `inventario`   | F06 Inventario | Joaquin Nahuelpan |
| `portal`       | F07 Publicación autorizada y enlace privado del cliente | Krhisna Oyanedel |
| `pagos`        | F08 Pagos manuales y comprobante interno | Krhisna Oyanedel |
| `indicadores`  | F09 Indicadores de gestión | Joaquin Nahuelpan |
| `comun`        | Auditoría, archivos, PDF y formatos compartidos | Equipo |

## Reglas implementadas

- La reparación requiere un presupuesto aprobado por el cliente; el estado "lista" requiere control de calidad satisfactorio; la entrega exige saldo cero.
- El presupuesto vigente es la última versión aprobada. Los adicionales generan una versión nueva que acumula las líneas anteriores y requiere nueva aprobación. Los precios quedan guardados en cada versión.
- El descuento de stock se hace con una sola sentencia condicionada (`stock >= cantidad`), por lo que no puede quedar negativo aunque haya consumos simultáneos.
- Los pagos deben ser positivos y no superar el saldo. Solo administración anula pagos, con motivo; el registro original se conserva.
- Notas y fotos son internas hasta que recepción o administración las publica (queda autor y fecha).
- Solo administración emite y revoca enlaces. El enlace usa un token aleatorio de 256 bits; en la base se guarda solo su hash SHA-256, con vencimiento y revocación.
- Un mecánico solo ve y opera las órdenes asignadas a él.
- Las contraseñas se guardan con BCrypt y los formularios tienen protección CSRF.
- Las fotos se guardan fuera de la carpeta pública y se validan por contenido (JPG o PNG, máximo 5 MB).
