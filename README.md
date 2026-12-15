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

| Usuario   | Nombre                 | Perfil         |
|-----------|------------------------|----------------|
| admin     | Patricia Fuentes Rojas | Administración |
| recepcion | Camila Soto Herrera    | Recepción      |
| mecanico1 | Rodrigo Vergara Muñoz  | Mecánico       |
| mecanico2 | Felipe Contreras Díaz  | Mecánico       |

Además de los usuarios se cargan 23 clientes (17 personas y 6 empresas), 28 vehículos y 22 órdenes en todas las etapas: recibidas, en diagnóstico, esperando aprobación, en reparación, listas y entregadas, con diagnósticos, presupuestos y pagos. Todos los datos son ficticios; los RUT de los clientes agregados parten en 30.000.101 para no coincidir con personas reales. Las pruebas automatizadas usan solo el conjunto básico (`taller.datos-ampliados=false`).

Los datos se pierden al detener la aplicación.

## Ejecutar con Oracle

1. Crear el esquema ejecutando `src/main/resources/db/oracle-schema.sql` en SQL Developer.
2. Definir las variables de entorno (las credenciales no se guardan en el repositorio):

```bash
export ORACLE_URL=jdbc:oracle:thin:@localhost:1521/FREEPDB1
export ORACLE_USER=taller
export ORACLE_PASSWORD=********
export TALLER_ADMIN_PASSWORD=********   # crea el usuario "admin" si la tabla USUARIO está vacía
export TALLER_CLAVE_ENLACES=********   # clave AES de 256 bits en Base64: openssl rand -base64 32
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

## Ejecutar con Docker

```bash
docker compose up --build
```

Levanta el sistema en http://localhost:8080 con el perfil de desarrollo. Para publicarlo en Azure, siga `docs/despliegue-azure.md`.

## Pruebas

```bash
mvn test
```

Ejecuta las pruebas unitarias y de integración y genera el informe de cobertura en `target/site/jacoco/index.html`. Las pruebas de interfaz, concurrencia y rendimiento están en `pruebas/` (ver `pruebas/README.md`).

| Documento | Contenido |
|---|---|
| `docs/registro-pruebas.md` | Hoja de resultados de los 31 casos del Plan de Pruebas |
| `docs/registro-defectos.md` | Defectos encontrados, gravedad, impacto, corrección y regresión |
| `docs/optimizacion-rendimiento.md` | Optimizaciones aplicadas y resultados de tiempos y recursos |
| `docs/cambios-respecto-exp1.md` | Cambios respecto del documento de la Experiencia 1 y su justificación |
| `docs/matriz-requisitos.md` | Cumplimiento de los requisitos del documento de la Experiencia 1 |
| `docs/manual-usuario.md` | Manual de usuario por perfil |
| `docs/oracle-autonomous.md` | Conexión con Oracle Autonomous y verificación con Postman |
| `docs/despliegue-azure.md` | Publicación en Azure Container Apps |
| `postman/` | Colección y entornos de Postman para consultar la base de datos |
| `docs/respaldo-restauracion.md` | Procedimiento de respaldo y restauración (CP29) |
| `docs/cambios-documentacion.md` | Documentos actualizados respecto de la Experiencia 1 |

## Estructura del proyecto

Arquitectura monolítica por capas (MVC), con un paquete por capa:

```
src/main/java/cl/duoc/taller/
├── config/         Carga de datos de demostración y administrador inicial
├── controller/     Controladores web (rutas y vistas)
├── dto/            Formularios y objetos de transferencia hacia las vistas
├── entity/         Entidades JPA (tablas de Oracle)
├── enums/          Estados, roles y catálogos fijos
├── exception/      Excepciones de negocio y manejo de errores
├── repository/     Acceso a datos con Spring Data JPA
├── security/       Configuración de Spring Security y control de acceso por orden
├── service/        Reglas de negocio, generación de PDF y almacenamiento de fotos
└── util/           Formatos, validación de RUT y utilidades de presentación

src/main/resources/
├── templates/      Vistas Thymeleaf, una carpeta por sección
├── static/css/     Hoja de estilos del sistema
├── static/js/      Interacciones (menú móvil, confirmaciones, pestañas, copiado)
├── static/vendor/  Bootstrap 5.3, Bootstrap Icons y tipografía Barlow (licencias incluidas)
└── db/             Script del esquema Oracle
```

Los recursos visuales se sirven desde el propio proyecto, por lo que la aplicación funciona sin conexión a internet.

| Función | Controlador | Servicio | Responsable |
|---------|-------------|----------|-------------|
| F01 Usuarios y permisos | `UsuarioController` | `UsuarioService` | Jerko Zavedra |
| F02 Clientes y vehículos | `ClienteController` | `ClienteService` | Jerko Zavedra |
| F03 Servicios y tarifas | `ServicioController` | `ServicioService` | Jerko Zavedra |
| F04 Órdenes de trabajo | `OrdenController` | `OrdenService` | Joaquin Nahuelpan |
| F05 Diagnósticos y presupuestos | `PresupuestoController` | `PresupuestoService`, `PresupuestoPdf` | Krhisna Oyanedel |
| F06 Inventario | `InventarioController` | `InventarioService` | Joaquin Nahuelpan |
| F07 Publicación y seguimiento del cliente | `PortalController`, `EnlaceController` | `PortalService`, `EnlaceService`, `PublicacionService` | Krhisna Oyanedel |
| F08 Pagos | `PagoController` | `PagoService`, `SaldoService`, `ComprobantePdf` | Krhisna Oyanedel |
| F09 Indicadores | `IndicadoresController` | `IndicadoresService` | Joaquin Nahuelpan |

## Interfaz

- Diseño adaptable: menú lateral en computador y menú desplegable en celular; las tablas se transforman en fichas en pantallas pequeñas.
- Tablero de órdenes por etapa con filtro inmediato por patente, motivo o mecánico.
- Detalle de orden con recorrido de etapas y pestañas por tema (resumen, diagnóstico y presupuesto, avances, repuestos, pagos y cliente).
- Las acciones irreversibles (anular pagos, revocar enlaces, autorizar presupuestos, descartar borradores) piden confirmación.
- Portal del cliente diseñado primero para celular.

## Reglas implementadas

- La reparación requiere un presupuesto aprobado por el cliente; el estado "lista" requiere control de calidad satisfactorio; la entrega exige saldo cero.
- El presupuesto vigente es la última versión aprobada. Los adicionales generan una versión nueva que acumula las líneas anteriores y requiere nueva aprobación. Los precios quedan guardados en cada versión.
- El descuento de stock se hace con una sola sentencia condicionada (`stock >= cantidad`), por lo que no puede quedar negativo aunque haya consumos simultáneos.
- Los pagos deben ser positivos y no superar el saldo. Solo administración anula pagos, con motivo; el registro original se conserva.
- Notas y fotos son internas hasta que recepción o administración las publica (queda autor y fecha).
- Solo administración emite y revoca enlaces, uno vigente por orden: emitir uno nuevo revoca el anterior. El enlace usa un token aleatorio de 256 bits; el acceso se valida con su hash SHA-256, con vencimiento y revocación.
- Recepción ve el enlace vigente en la orden y lo comparte manualmente con los botones "Enviar por WhatsApp" (abre wa.me con el mensaje redactado) y "Enviar por correo" (abre el correo del equipo). El sistema no envía mensajes automáticos.
- Para poder mostrar el enlace a recepción, además del hash se guarda una copia cifrada con AES-256-GCM. La clave se define en `TALLER_CLAVE_ENLACES` y no se guarda en el repositorio ni en la base de datos.
- Un mecánico solo ve y opera las órdenes asignadas a él.
- Las contraseñas se guardan con BCrypt y los formularios tienen protección CSRF.
- Las fotos se guardan fuera de la carpeta pública y se validan por contenido (JPG o PNG, máximo 5 MB).
