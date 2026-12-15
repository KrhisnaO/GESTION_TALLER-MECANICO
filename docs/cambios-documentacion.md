# Documentos actualizados respecto de la Experiencia 1

| Documento | Ubicación en el repositorio | Cambios |
|---|---|---|
| Propuesta técnica | `docs/` (versión actualizada del documento del grupo) | Arquitectura monolítica por capas con paquetes controller, service, repository, entity, dto, exception, security, config y util. Despliegue en Azure Container Apps. Seguridad del enlace: validación por hash y copia cifrada para que recepción pueda compartirlo. |
| Plan de Pruebas | `docs/registro-pruebas.md` | Hoja de resultados con los 31 casos, tipo de prueba y herramienta. CP17 y CP18 incorporan que recepción ve el enlace vigente y que existe un solo enlace activo por orden. Herramientas: JUnit, Mockito, MockMvc, JaCoCo, Playwright y scripts Python con Actuator para CP16 y CP31. |
| Plan de Gestión de Calidad | `docs/registro-defectos.md` | Aplicación de la escala de gravedad e impacto al registro de defectos y procedimiento de regresión. |
| Registro de defectos | `docs/registro-defectos.md` | Nuevo. Dieciséis defectos clasificados y corregidos, con su prueba de regresión. |
| Optimización de rendimiento | `docs/optimizacion-rendimiento.md` | Nuevo. Optimizaciones aplicadas, aspectos medidos y tabla de resultados. |
| Respaldo y restauración | `docs/respaldo-restauracion.md` | Nuevo. Procedimiento y lista de control para CP29. |
| Cambios respecto de la Experiencia 1 | `docs/cambios-respecto-exp1.md` | Nuevo. Diferencias con el documento, motivo, alternativas evaluadas y resguardos. |
| Matriz de requisitos | `docs/matriz-requisitos.md` | Nuevo. Cumplimiento de cada función, regla y tecnología comprometida en la Experiencia 1. |
| Manual de usuario (T21) | `docs/manual-usuario.md` | Nuevo. Uso por perfil, mensajes frecuentes y referencia a instalación y respaldo. |
| Despliegue en Azure | `azure/desplegar.sh`, `docs/despliegue-azure.md` | Nuevo. Script que crea o actualiza todos los recursos de Azure y muestra la dirección pública. |
| Conexión Oracle y consultas | `docs/oracle-autonomous.md`, `postman/` | Nuevo. Usuario TALLER en Oracle Autonomous, wallet y colección de Postman con las rutas de consulta `/api`. |
| Manual de instalación | `README.md` | Ejecución local, con Oracle y con Docker; estructura del proyecto; pruebas. |
| Script de base de datos | `src/main/resources/db/oracle-schema.sql` | Tabla `rol` con sus tres perfiles y clave foránea desde `usuario`; columna `token_cifrado` en `enlace_cliente`. |
| Guía de pruebas | `pruebas/README.md` | Nuevo. Cómo ejecutar cada prueba y dónde quedan las evidencias. |
| Datos de demostración ampliados | `config/DatosDemoAmpliados.java`, `README.md` | Nuevo. 20 clientes, 24 vehículos y 20 órdenes ficticias en todas las etapas, con diagnósticos, presupuestos y pagos. Se cargan una sola vez junto a los datos de demostración y no se usan en las pruebas automatizadas. |
| Demostración de pruebas | `pruebas/demostracion.sh`, `pruebas/README.md` | Nuevo. Ejecuta en orden todas las pruebas automatizadas, con pausas y navegador visible, para grabar la evidencia en video. |
