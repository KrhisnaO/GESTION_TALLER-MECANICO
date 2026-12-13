# Documentos actualizados respecto de la Experiencia 1

| Documento | Ubicación en el repositorio | Cambios |
|---|---|---|
| Propuesta técnica | `docs/` (versión actualizada del documento del grupo) | Arquitectura monolítica por capas con paquetes controller, service, repository, entity, dto, exception, security, config y util. Despliegue en Azure Container Apps. Seguridad del enlace: validación por hash y copia cifrada para que recepción pueda compartirlo. |
| Plan de Pruebas | `docs/registro-pruebas.md` | Hoja de resultados con los 31 casos, tipo de prueba y herramienta. CP17 y CP18 incorporan que recepción ve el enlace vigente y que existe un solo enlace activo por orden. Herramientas: JUnit, MockMvc, JaCoCo, Playwright y scripts Python con Actuator para CP16 y CP31. |
| Plan de Gestión de Calidad | `docs/registro-defectos.md` | Aplicación de la escala de gravedad e impacto al registro de defectos y procedimiento de regresión. |
| Registro de defectos | `docs/registro-defectos.md` | Nuevo. Dieciséis defectos clasificados y corregidos, con su prueba de regresión. |
| Optimización de rendimiento | `docs/optimizacion-rendimiento.md` | Nuevo. Optimizaciones aplicadas, aspectos medidos y tabla de resultados. |
| Guía de despliegue | `docs/despliegue-azure.md` | Nuevo. Pasos para publicar el sistema en Azure. |
| Respaldo y restauración | `docs/respaldo-restauracion.md` | Nuevo. Procedimiento y lista de control para CP29. |
| Manual de instalación | `README.md` | Ejecución local, con Oracle y con Docker; estructura del proyecto; pruebas. |
| Script de base de datos | `src/main/resources/db/oracle-schema.sql` | Columna `token_cifrado` en `enlace_cliente`. |
| Guía de pruebas | `pruebas/README.md` | Nuevo. Cómo ejecutar cada prueba y dónde quedan las evidencias. |
