# Optimización de rendimiento

Criterio de aceptación E5: al menos 95 % de las consultas en 3 segundos o menos bajo el escenario CP31 (500 órdenes ficticias, cinco usuarios simultáneos, 100 consultas: búsqueda de vehículos, tablero, seguimiento y reportes).

## Aspectos medidos

| Aspecto | Qué se mide | Cómo se mide |
|---|---|---|
| Tiempo de respuesta | Mediana, percentil 95 y máximo por tipo de consulta | `pruebas/rendimiento_cp31.py` (tiempo de cada solicitud) y métrica `http.server.requests` de Actuator |
| Consumo de recursos | CPU del proceso, memoria heap, hilos y conexiones activas a la base de datos | `rendimiento_cp31.py` consulta `/actuator/metrics` cada segundo; en Azure, además, métricas del contenedor |
| Eficiencia general | Solicitudes por segundo, sentencias SQL por solicitud y peso transferido por página | Resumen de `rendimiento_cp31.py`, registro de Hibernate (perfil `rendimiento`) y herramientas del navegador (pestaña Red) |

## Optimizaciones aplicadas

| N.º | Problema detectado | Cambio | Efecto esperado |
|---|---|---|---|
| O1 | Tablero e historial: una consulta adicional por cada orden para su vehículo, cliente y mecánico (D11). | `@EntityGraph` en las consultas de `OrdenRepository`. | Con N órdenes abiertas pasa de hasta 1 + 3N sentencias a 1. |
| O2 | Indicadores: tres consultas por cada orden del período (D12). | Presupuestos aprobados y sumas de pagos agrupados por orden, en lotes de 900 identificadores. | Con 500 órdenes pasa de cerca de 1.500 sentencias a menos de 30. |
| O3 | Colecciones perezosas (vehículos de cada cliente, líneas de presupuesto) cargadas de a una. | `hibernate.default_batch_fetch_size=25`. | Las colecciones se cargan en grupos de 25. |
| O4 | Páginas, CSS y JavaScript sin comprimir. | `server.compression.enabled=true` para HTML, CSS, JavaScript y JSON sobre 1 KB. | Menor peso transferido, especialmente en celular. |
| O5 | Recursos estáticos descargados en cada visita. | Caché de 30 días y versionado por contenido de CSS y JavaScript (`spring.web.resources.chain`). | Las visitas siguientes no vuelven a descargar Bootstrap, íconos ni fuentes; al cambiar el CSS cambia su nombre y se descarga la versión nueva. |
| O6 | Dependencia de servidores externos para Bootstrap y fuentes. | Bootstrap, íconos y tipografía se sirven desde el propio sistema. | Sin esperas por servicios externos y funcionamiento sin internet. |
| O7 | Descuento de stock con lectura y escritura separadas. | Una sola sentencia `UPDATE ... WHERE stock >= cantidad`. | Sin bloqueos largos y sin stock negativo con consumos simultáneos (CP16). |
| O8 | Memoria de la JVM fija en el contenedor. | `-XX:MaxRAMPercentage=75 -XX:+UseG1GC` en el `Dockerfile`; límites de CPU y memoria en `docker-compose.yml`. | La aplicación se ajusta a la memoria asignada por Azure sin ser detenida por exceso de consumo. |
| O9 | Sin visibilidad del comportamiento en producción. | Spring Boot Actuator con salud, métricas y percentiles 50 y 95 de tiempos de respuesta. | Monitoreo y sondas de salud en Azure Container Apps. |

## Balanceo de carga

No se aplica. El taller tiene una sucursal y el escenario CP31 considera cinco usuarios simultáneos, por lo que una réplica es suficiente. La sesión se guarda en memoria del servidor; si en el futuro se necesitan varias réplicas, primero habría que guardar la sesión en un almacén compartido. Ver `docs/despliegue-azure.md`.

## Resultados de la medición

Completar con los archivos de `pruebas/resultados/`:

| Entorno | Versión | Correctas en 3 s o menos | Mediana búsqueda | Mediana tablero | Mediana seguimiento | Mediana reportes | Percentil 95 general | CPU máx. | Heap máx. | Solicitudes por segundo |
|---|---|---|---|---|---|---|---|---|---|---|
| Local, macOS, H2 (13-12-2026 15:35) | 1.2 | 100 / 100 | 12 ms | 117 ms | 11 ms | 39 ms | 142 ms (tablero) | 51,7 % | 97,1 MB | 107,6 |
| Azure Container Apps eastus2 con Oracle Autonomous en Santiago, datos de demostración (14-12-2026 20:15) | 1.3 | 98 / 100 | 1.110 ms | 1.354 ms | 2.354 ms | 1.835 ms | 2.978 ms (seguimiento) | 40,3 % | 210,7 MB | 2,8 |

En Azure las 100 consultas respondieron sin errores y 98 quedaron bajo 3 s, por lo que se cumple E5 (95). Las dos que superaron el umbral fueron del tablero (3.105 ms) y del seguimiento (3.076 ms). Los tiempos son mucho mayores que en local porque la aplicación está en Estados Unidos (eastus2) y la base en Santiago: cada sentencia SQL cruza esa distancia. La suscripción de Duoc no permite regiones de Chile (solo eastus2, northcentralus y westus3). El seguimiento del cliente es la consulta más lenta porque carga orden, presupuesto, avances publicados y pagos por separado; reducir sus sentencias SQL es la siguiente optimización. La CPU (40 %) y la memoria (211 MB de heap) tienen margen, por lo que el límite es la latencia hacia la base y no los recursos.

| Página | Sentencias SQL por solicitud | Peso transferido |
|---|---|---|
| Tablero de órdenes | | |
| Indicadores (90 días) | | |
| Portal del cliente | | |
