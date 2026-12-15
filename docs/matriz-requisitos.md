# Matriz de requisitos

Comparación entre lo comprometido en el documento de la Experiencia 1 (propuesta, propuesta técnica, planes y plan de trabajo) y lo implementado en la versión 1.2.

Estados: **Cumple** (implementado y probado), **Cumple con cambio** (implementado con una diferencia que debe informarse al profesor), **Pendiente** (falta hacerlo).

## Funciones

| Requisito | Estado | Implementación | Evidencia |
|---|---|---|---|
| F01 Tres perfiles internos, sesión, cierre y autorización por rol | Cumple | `SecurityConfig`, `UsuarioService`, `@PreAuthorize` en servicios | `PermisosWebTest`, CP26 |
| F01 Cuentas desactivadas no ingresan | Cumple | `UsuarioDetailsService`, `UsuarioActual` | CP01 manual pendiente |
| F02 Clientes persona y empresa, vehículos por cliente, búsqueda e historial | Cumple | `ClienteService`, `ClienteController` | CP26 |
| F02 Rechazo de RUT inválido y patente duplicada | Cumple | `Rut`, `ClienteService` | `RutTest`, CP04 manual pendiente |
| F03 Servicios fijos y por hora; solo administración modifica | Cumple | `ServicioService` | `FlujoOrdenTest` (CP06) |
| F03 Precios cotizados conservados | Cumple | `DetallePresupuesto` guarda el precio | CP06 aprobado |
| F04 Recepción con kilometraje, combustible, pertenencias y fotos | Cumple | `OrdenService`, `AlmacenArchivos` | CP26 |
| F04 Asignación, estados, historial con autor y fecha, tablero | Cumple | `OrdenService`, `HistorialEstado` | CP08 aprobado |
| F04 Reparación exige presupuesto aprobado; lista exige control; entrega exige saldo cero | Cumple | `OrdenService.cambiarEstado` | CP09 aprobado |
| F04 El mecánico solo opera sus órdenes | Cumple | `AccesoOrden` | CP08 aprobado |
| F05 Diagnóstico del mecánico asignado | Cumple | `PresupuestoService.registrarDiagnostico` | CP08, CP26 |
| F05 Presupuesto con IVA configurable, PDF y autorización de administración | Cumple | `PresupuestoService`, `PresupuestoPdf` | CP11 automatizado aprobado |
| F05 Versiones acumuladas; vigente es la última aprobada | Cumple | `PresupuestoService.crearVersion` | CP12 aprobado |
| F05 Decisión del cliente con confirmación explícita | Cumple | `PortalService.decidir` | CP13 aprobado |
| F06 Entradas, consumos por orden, reversas y ajustes con motivo | Cumple | `InventarioService` | CP14 y CP15 aprobados |
| F06 Stock nunca negativo, incluso con consumos simultáneos | Cumple | Actualización condicionada en `RepuestoRepository` | CP16 aprobado |
| F06 Alerta de stock mínimo | Cumple | `Repuesto.isBajoMinimo`, vista de inventario | CP14 aprobado |
| F07 Publicación autorizada por recepción o administración con autor y fecha | Cumple | `PublicacionService`, auditoría | CP26 |
| F07 Enlace por orden con vencimiento y revocación, emitido solo por administración | Cumple | `EnlaceService` | CP17 y CP18 aprobados |
| F07 Recepción comparte el enlace manualmente | Cumple con cambio | Recepción ve el enlace vigente y lo envía con botones de WhatsApp y correo que abren el mensaje sin enviarlo | CP26 |
| F07 Token aleatorio almacenado como hash | Cumple con cambio | El acceso se valida con el hash SHA-256. Además se guarda una copia cifrada (AES-256-GCM) para que recepción pueda ver el enlace; motivo en `docs/cambios-respecto-exp1.md` (C1) | `CifradoEnlacesTest` |
| F07 El cliente no ve notas internas, costos ni datos ajenos | Cumple | `PortalService` filtra lo publicado y la orden del enlace | CP26; CP19 manual pendiente |
| F08 Abonos y pagos manuales que no superan el saldo | Cumple | `PagoService` | CP20 y CP21 automatizados aprobados |
| F08 Anulación solo por administración con motivo | Cumple | `PagoService.anular` | CP22 aprobado |
| F08 Comprobante interno sin carácter tributario | Cumple | `ComprobantePdf` | CP20 revisión del PDF pendiente |
| F09 Cobros, saldos, servicios aprobados y tiempo de recepción a entrega, solo para administración | Cumple | `IndicadoresService` | CP23, CP24 y CP25 aprobados |

## Tecnología y arquitectura

| Requisito | Estado | Detalle |
|---|---|---|
| Java, Spring Boot, Spring MVC y Spring Security | Cumple | Spring Boot 3.4 |
| Oracle con Spring Data JPA, Hibernate y JDBC | Cumple | Sistema publicado en Azure conectado a Oracle Autonomous con wallet; colección de Postman aprobada (16 de 16, 14-12-2026) |
| Claves, restricciones e índices versionados | Cumple | `src/main/resources/db/oracle-schema.sql` |
| Roles como tabla del modelo lógico | Cumple | Tabla `ROL` con clave foránea desde `USUARIO` (`Perfil`, `CatalogoRoles`) |
| Thymeleaf, Bootstrap y JavaScript; diseño adaptable | Cumple | CP26 aprobado en computador y celular |
| PDF con Apache PDFBox | Cumple | Presupuesto y comprobante |
| Fotos fuera de carpeta pública con tipo y tamaño restringidos | Cumple | `AlmacenArchivos`; `AlmacenArchivosTest` |
| Arquitectura monolítica modular por capas | Cumple | Paquetes por capa |
| Contraseñas con hash y credenciales Oracle fuera del repositorio | Cumple | BCrypt y variables de entorno |
| HTTPS si se expone el entorno | Cumple | Azure Container Apps entrega HTTPS: https://taller-mecanico.blackhill-fb183111.eastus2.azurecontainerapps.io |
| Pruebas con JUnit, Spring Boot Test y MockMvc | Cumple | 29 pruebas aprobadas el 13-12-2026; se agregan 6 de la API de consulta (`ApiConsultaTest`) |
| Pruebas con Mockito | Cumple (por ejecutar) | `PagoServiceTest` y `InventarioServiceTest` prueban reglas de pago y stock con repositorios simulados |
| Pruebas de integración con Oracle | Pendiente | Las pruebas usan H2 |
| Repositorio en GitHub | Pendiente | Falta subir el proyecto |

## Plan de trabajo y criterios de aceptación

| Requisito | Estado | Detalle |
|---|---|---|
| E1 100 % de casos ejecutados y cero defectos críticos abiertos | Pendiente | 15 de 31 casos aprobados por completo y 8 con su parte automatizada; ningún defecto crítico abierto |
| E2 Permisos y aislamiento de enlaces | Cumple en lo automatizado | Faltan las verificaciones manuales por ruta directa (CP02, CP17, CP27) |
| E3 Cálculos, stock e indicadores | Cumple | CP11 a CP16 y CP20 a CP25 |
| E4 Usabilidad en computador y celular | Pendiente | CP30 con al menos tres personas |
| E5 95 % de consultas en 3 segundos o menos | Cumple | CP31: 100 de 100 en local; falta medir en Azure |
| E6 Restauración de Oracle y fotos | Pendiente | CP29, procedimiento en `docs/respaldo-restauracion.md` |
| T21 Manual con instalación, uso por perfil, copia y restauración | Cumple | `docs/manual-usuario.md` |

## Cambios y agregados respecto del documento

El detalle y la justificación de cada uno están en `docs/cambios-respecto-exp1.md`: cambios C1 a C5 (copia cifrada del enlace, publicación en Azure, Oracle Autonomous y herramientas de prueba de carga), corrección C2 (tabla de roles) y agregados A1 a A9.
