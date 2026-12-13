# Registro de ejecución de pruebas

Hoja de resultados del Plan de Pruebas. Cada caso se registra con versión, fecha, ejecutor, resultado y evidencia. Los casos marcados "Pendiente" aún no se ejecutan contra la versión final.

- Casos definidos: 31 (27 críticos y 4 no críticos)
- Casos con automatización total o parcial: 25
- Meta E1: 100 % de casos ejecutados, 100 % de críticos aprobados, al menos 95 % de no críticos aprobados y cero defectos críticos abiertos.

| Caso | Nombre | Funciones | Criticidad | Tipo de prueba | Evidencia | Estado | Versión y fecha | Ejecutor | Resultado obtenido |
|---|---|---|---|---|---|---|---|---|---|
| CP01 | Acceso y ciclo de cuentas | F01 | Crítico | Manual | Capturas de ingreso válido, clave errónea, cuenta desactivada y sesión cerrada | Pendiente |  |  |  |
| CP02 | Matriz de permisos | F01, F04, F09 | Crítico | Automatizada (PermisosWebTest) y manual por ruta directa | Informe Surefire y capturas de respuesta 403 | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta la verificación manual por ruta directa |
| CP03 | Clientes y vehículos | F02 | Crítico | Manual | Capturas de búsqueda por nombre, RUT y patente e historial | Pendiente |  |  |  |
| CP04 | Validación e historial | F02 | Crítico | Automatizada (RutTest) y manual | Informe Surefire y capturas de mensajes de validación | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta la verificación manual de mensajes y desactivación |
| CP05 | Servicios y tarifas | F03 | No crítico | Manual | Capturas por perfil | Pendiente |  |  |  |
| CP06 | Precios históricos | F03, F05 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire y PDF del presupuesto | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP07 | Recepción de orden | F04 | Crítico | Automatizada (e2e_recorrido.py, pasos 1 a 3) | Capturas del recorrido | Pendiente |  |  |  |
| CP08 | Asignación y estados | F04 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire e historial de estados | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP09 | Condiciones de avance | F04 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP10 | Diagnóstico | F05 | Crítico | Automatizada (FlujoOrdenTest, e2e) y manual | Informe Surefire y capturas | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta la verificación manual de fotos de diagnóstico |
| CP11 | Cálculo y PDF | F05 | Crítico | Automatizada (FlujoOrdenTest) y revisión del PDF | Informe Surefire, PDF y consulta Oracle | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta contrastar el PDF y Oracle |
| CP12 | Nueva versión acumulada | F05 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP13 | Decisión del cliente | F05, F07 | Crítico | Automatizada (FlujoOrdenTest, e2e paso 11) | Informe Surefire y capturas del portal | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP14 | Movimientos y mínimo | F06 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP15 | Stock insuficiente | F06 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP16 | Consumos simultáneos | F06 | Crítico | Automatizada (concurrencia_stock.py) | pruebas/resultados/cp16-*.md | Aprobado | 1.2, 13-12-2026 15:28 | Krhisna Oyanedel | Dos consumos simultáneos de la última unidad (respuestas en 25 y 26 ms): un solo consumo registrado y stock final 0. Evidencia: pruebas/resultados/cp16-20261213-152800.md |
| CP17 | Aislamiento del enlace | F07 | Crítico | Automatizada (FlujoOrdenTest, PermisosWebTest) y manual por ruta directa | Informe Surefire y capturas | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta la verificación manual por ruta directa a archivos ajenos |
| CP18 | Vencimiento y revocación | F07 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP19 | Contenido publicado | F07 | Crítico | Automatizada (e2e pasos 8 y 11) y manual | Capturas antes y después de publicar | Pendiente |  |  |  |
| CP20 | Abonos y comprobante | F08 | Crítico | Automatizada (FlujoOrdenTest) y revisión del comprobante | Informe Surefire y comprobante PDF | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta revisar el comprobante PDF |
| CP21 | Pagos inválidos | F08 | Crítico | Automatizada (FlujoOrdenTest) y solicitud directa | Informe Surefire | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta la solicitud directa |
| CP22 | Anulación de pago | F08 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP23 | Totales y duración | F09 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP24 | Filtros y acceso a informes | F09 | Crítico | Automatizada (FlujoOrdenTest, PermisosWebTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP25 | Servicios presupuestados | F09 | Crítico | Automatizada (FlujoOrdenTest) | Informe Surefire | Aprobado | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Informe Surefire de la ejecución de mvn test (29 pruebas, 0 fallas) |
| CP26 | Recorrido completo | F01 a F09 | Crítico | Automatizada (e2e_recorrido.py en computador y celular) | pruebas/resultados/cp26-*/informe.md y capturas | Aprobado | 1.2, 13-12-2026 15:21 (computador) y 15:31 (celular) | Krhisna Oyanedel | 16 de 16 pasos aprobados en computador (4,3 s) y en celular (9,7 s). Evidencia: pruebas/resultados/cp26-computador-20261213-152120 y cp26-movil-20261213-153139 |
| CP27 | Validaciones de seguridad | Transversal | Crítico | Manual (rutas sin sesión, rol incorrecto, CSRF, registros) | Capturas y extracto del registro sin enlaces | Pendiente |  |  |  |
| CP28 | Fotos y documentos | F04, F05, F07 | No crítico | Automatizada (AlmacenArchivosTest, DocumentoPdfTest) y manual en celular | Informe Surefire y capturas | Parte automatizada aprobada | 1.2, 13-12-2026 15:30 | Krhisna Oyanedel | Pruebas automatizadas aprobadas; falta la verificación manual en celular |
| CP29 | Restauración completa | Transversal | Crítico | Manual (docs/respaldo-restauracion.md) | Lista de control completada | Pendiente |  |  |  |
| CP30 | Usabilidad y compatibilidad | Transversal | No crítico | Manual con al menos tres personas | Guion de observación completado | Pendiente |  |  |  |
| CP31 | Tiempo de respuesta | Transversal | No crítico | Automatizada (rendimiento_cp31.py) | pruebas/resultados/cp31-*.md y CSV | Aprobado | 1.2, 13-12-2026 15:35 | Krhisna Oyanedel | 100 de 100 consultas en 3 s o menos con 500 órdenes y 5 usuarios; percentil 95 máximo 142 ms (tablero); 107,6 solicitudes por segundo. Evidencia: pruebas/resultados/cp31-* (informe y dos CSV) |

## Resumen de ejecución

Completar al terminar la ejecución:

| Indicador | Resultado |
|---|---|
| Casos ejecutados / definidos | / 31 |
| Críticos aprobados / críticos definidos | / 27 |
| No críticos aprobados / no críticos definidos | / 4 |
| Defectos críticos abiertos | |
| Pruebas JUnit ejecutadas / fallidas | 29 / 0 (13-12-2026 15:30) |
| Cobertura de líneas (JaCoCo) | |

## Bitácora de ejecución

Registro cronológico de cada ejecución, incluidos los intentos que no llegaron a probar el sistema.

| Fecha y hora | Prueba | Entorno | Resultado | Causa | Acción |
|---|---|---|---|---|---|
| 13-12-2026 15:00 | `e2e_recorrido.py` (CP26) | macOS, Python 3.12, local | No ejecutada | El comando `python` no existe en macOS; corresponde `python3`. Incidencia del entorno, no del sistema. | Se usa `python3` en todas las instrucciones. |
| 13-12-2026 15:01 | `e2e_recorrido.py` (CP26) | macOS, local | No ejecutada | `ERR_CONNECTION_REFUSED`: el sistema no estaba iniciado en http://localhost:8080. Incidencia de ejecución, no del sistema. | Iniciar con `mvn spring-boot:run` en otra terminal antes de las pruebas. |
| 13-12-2026 15:02 | `e2e_recorrido.py` (CP26) | macOS, local, Chromium 131 | Rechazado en el paso 1 | El sistema inició y el ingreso como recepción funcionó. Falla del script al ubicar el campo RUT (defecto D17). | Script corregido; repetir la ejecución. |
| 13-12-2026 15:18 | `e2e_recorrido.py` (CP26) | macOS, local, Chromium 131 | Rechazado en el paso 6 | Pasos 1 a 5 aprobados (registro de cliente y vehículo, recepción, diagnóstico y nota interna). Falla del script al verificar la línea del presupuesto (defecto D18). | Script corregido; repetir la ejecución. |
| 13-12-2026 15:21 | `e2e_recorrido.py` (CP26) | macOS, local, Chromium 131, 1366 x 860 | Aprobado | 16 de 16 pasos correctos con los cuatro perfiles; vehículo de prueba QA4082. Confirma la corrección de D17 y D18. | Ejecutar en modo celular (`--movil`). |
| 13-12-2026 15:23 | `e2e_recorrido.py --movil` (CP26) | macOS, local, Chromium 131, 390 x 844 | Rechazado en el paso 6 | Pasos 1 a 5 aprobados en pantalla de celular. Falla del script al verificar la línea del presupuesto en el diseño de fichas (defecto D19). | Script corregido; repetir la ejecución en modo celular. |
| 13-12-2026 15:28 | `concurrencia_stock.py` (CP16) | macOS, local | Aprobado | Orden 1, repuesto CP16-152800 con stock 1; dos sesiones (administración y recepción) consumen al mismo tiempo. Stock final 0 y un consumo. | Ninguna. |
| 13-12-2026 15:30 | `mvn test` (JUnit y JaCoCo) | macOS, local, H2 | Aprobado | 29 pruebas en 7 clases: 0 fallas, 0 errores, 0 omitidas; 14,4 s. JaCoCo analizó 82 clases. | Revisar el porcentaje de cobertura en target/site/jacoco/index.html. |
| 13-12-2026 15:31 | `e2e_recorrido.py --movil` (CP26) | macOS, local, Chromium 131, 390 x 844 | Aprobado | 16 de 16 pasos correctos en pantalla de celular; vehículo QA2521. Confirma la corrección de D19. Observación: los pasos 4, 5, 8 y 15 tardaron entre 1 y 3,1 s, frente a menos de 0,7 s en computador. Se descartó que el aviso de confirmación tape los botones (reproducción: 68 ms sin aviso y 49 ms con aviso). Todos los pasos quedan bajo el umbral de 3 s de E5, salvo el paso 15 (3,05 s), que incluye dos acciones: registrar el pago y entregar. | Revisar los tiempos de celular con CP31. |
| 13-12-2026 15:34 | `rendimiento_cp31.py` (CP31) | macOS, local, perfil dev y rendimiento | No ejecutada | Se ejecutó desde la carpeta raíz del proyecto en lugar de `pruebas/`, por lo que no se encontraron el script ni el archivo del enlace. Incidencia de ejecución, no del sistema. | Ejecutar desde `pruebas/`. |
| 13-12-2026 15:35 | `rendimiento_cp31.py` (CP31) | macOS, local, H2, 500 órdenes de prueba | Aprobado | 100 de 100 consultas correctas en 3 s o menos (meta E5: 95). Medianas: búsqueda 12 ms, tablero 117 ms, seguimiento 11 ms, reportes 39 ms. CPU máxima 51,7 %; heap máximo 97,1 MB; 22 hilos; máximo 5 conexiones a la base de datos. La prueba duró 0,9 s, por lo que los recursos se muestrearon pocas veces. | Repetir la medición en Azure. |
