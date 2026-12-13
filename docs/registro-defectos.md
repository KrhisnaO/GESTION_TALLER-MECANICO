# Registro de defectos

Registro según el procedimiento 4 del Plan de Pruebas: identificador, caso, versión, pasos, esperado, obtenido, gravedad, impacto, evidencia, responsable y estado.

## Cómo se detectaron

Los defectos D01 a D16 se detectaron antes de la ejecución completa del plan, mediante dos técnicas:

- **Revisión estática del código** asistida con IA para QA: lectura de reglas de negocio, consultas, plantillas y configuración contra los casos del Plan de Pruebas.
- **Revisión visual** de las pantallas en computador (1440 x 900) y celular (390 x 844), con capturas automatizadas en Playwright.

Desde D17 se registran los defectos encontrados al ejecutar `mvn test`, `e2e_recorrido.py`, `concurrencia_stock.py`, `rendimiento_cp31.py` y las pruebas manuales. También se registran los defectos de los propios scripts de prueba, indicando que no afectan al sistema.

## Escalas

**Gravedad**, según el Plan de Gestión de Calidad:

| Gravedad | Criterio |
|---|---|
| Crítica | Impide completar el recorrido principal, permite acceso indebido o produce pérdida de datos, cálculos o stock incorrectos (fallos E2, E3 o E6). Bloquea la entrega. |
| Alta | Una función no se completa sin ayuda o el resultado es incorrecto en un caso no crítico. |
| Media | La tarea es posible, pero con un error, un mensaje confuso o un costo de rendimiento que pone en riesgo E5. |
| Baja | Detalle visual o de redacción que no impide la tarea. |

**Impacto**, según la fila "Calidad" de la tabla de impacto del Plan de Gestión de Riesgos:

| Impacto | Criterio |
|---|---|
| Muy alto | Acceso indebido, pérdida de datos o error de cálculo o stock. |
| Alto | Fallo repetido de un criterio de aceptación no crítico. |
| Medio | La tarea requiere ayuda o existe un fallo no crítico. |
| Bajo | Mensaje o formato confuso; la tarea es posible. |
| Muy bajo | Detalle cosmético que no impide la tarea. |

## Resumen

| Gravedad | Cantidad | Corregidos |
|---|---|---|
| Crítica | 1 | 1 |
| Alta | 2 | 2 |
| Media | 12 | 12 |
| Baja | 4 | 4 |
| **Total** | **19** | **19** |

## Defectos

| ID | Caso | Función | Versión | Pasos para reproducir | Esperado | Obtenido | Gravedad | Impacto | Corrección | Prueba de regresión | Responsable | Estado |
|---|---|---|---|---|---|---|---|---|---|---|---|---|
| D01 | CP20, CP23 | F08, F09 | 1.0 | Consultar el saldo o los indicadores de una orden sin pagos registrados. | Saldo igual al total aprobado. | La consulta `coalesce(sum(monto), 0)` podía devolver un entero en lugar de un decimal y fallar la conversión al calcular el saldo. | Crítica | Muy alto | Las sumas se obtienen sin `coalesce` y el valor nulo se convierte a cero en `PagoRepository`. | `cp20Cp21Cp22PagosSaldosYAnulacion`, `cp23TotalesCobrosYDuracionDelPeriodo` | Krhisna Oyanedel | Cerrado (regresión aprobada el 13-12-2026) |
| D02 | CP17 | F07 | 1.0 | Administración emite el enlace; recepción abre la orden para compartirlo. | Recepción puede ver el enlace vigente y compartirlo manualmente. | El enlace se guardaba solo como hash y se mostraba una vez al administrador; recepción no podía compartirlo. | Alta | Alto | Se guarda además una copia cifrada con AES-256-GCM (clave fuera del repositorio) y se muestra a recepción con botones para WhatsApp y correo. El acceso se sigue validando con el hash. | `cp17Cp18EnlacePrivadoVigenteYRevocado`, paso 9 de `e2e_recorrido.py` | Krhisna Oyanedel | Cerrado (regresión aprobada el 13-12-2026) |
| D03 | CP20 | F08 | 1.0 | Hacer doble clic en "Registrar pago" con un abono menor al saldo. | Se registra un solo pago. | Ambos envíos eran válidos (cada uno menor al saldo) y se registraban dos pagos. | Alta | Alto | Los botones de envío se deshabilitan tras el primer clic. Además, el registro bloquea la orden en la base de datos (`PESSIMISTIC_WRITE`) mientras valida el saldo, para que dos pagos simultáneos nunca superen el total. | Manual: doble clic en "Registrar pago" (CP20) | Krhisna Oyanedel | Corregido |
| D04 | CP18 | F07 | 1.0 | Emitir dos enlaces para la misma orden. | Un solo enlace vigente por orden. | Quedaban varios enlaces activos, lo que dificultaba controlar quién tiene acceso. | Media | Medio | Al emitir un enlace nuevo se revocan los anteriores de la orden y queda registro en auditoría. | `cp17Cp18EnlacePrivadoVigenteYRevocado` | Krhisna Oyanedel | Cerrado (regresión aprobada el 13-12-2026) |
| D05 | CP03 | F02 | 1.2 | Abrir Clientes y vehículos con un cliente que tiene vehículos. | Se muestran las patentes de cada cliente. | La columna Vehículos quedaba vacía: en la plantilla, la inclusión del fragmento se procesaba antes que la iteración. | Media | Medio | Se separó la iteración en un bloque propio (`th:block th:each`). | Revisión visual de `clientes/lista.html` | Jerko Zavedra | Corregido |
| D06 | CP28 | F04 | 1.0 | Subir una foto de más de 5 MB. | Mensaje comprensible: "El archivo supera el tamaño máximo". | El límite del servidor era igual al de la regla y el rechazo mostraba una página de error genérica. | Media | Medio | El servidor acepta hasta 10 MB y la validación propia rechaza sobre 5 MB con mensaje; además se captura `MaxUploadSizeExceededException`. | `AlmacenArchivosTest.rechazaArchivoSobreElLimite` | Joaquin Nahuelpan | Cerrado (regresión aprobada el 13-12-2026) |
| D07 | CP28 | F04 | 1.0 | Subir una foto cuyo nombre incluye la ruta de Windows o caracteres no válidos. | Se guarda la foto con su nombre original. | El nombre se procesaba como ruta del sistema y podía provocar un error. | Media | Medio | Se extrae el nombre sin ruta mediante texto, sin interpretarlo como ruta. | `AlmacenArchivosTest.aceptaImagenPngYQuitaLaRutaDelNombre` | Joaquin Nahuelpan | Cerrado (regresión aprobada el 13-12-2026) |
| D08 | CP28 | F04 | 1.0 | Subir un archivo de texto renombrado como `.png`. | Rechazo por tipo no permitido. | Se debía confiar en el tipo declarado por el navegador. | Media | Medio | El tipo se detecta por el contenido del archivo (firma JPG o PNG), no por la extensión. | `AlmacenArchivosTest.rechazaArchivoQueNoEsImagenAunqueDigaSerlo` | Joaquin Nahuelpan | Cerrado (regresión aprobada el 13-12-2026) |
| D09 | CP21 | F08 | 1.0 | Ingresar el monto como "37.600". | Se interpreta como 37600 pesos. | El formato con separador de miles se rechazaba como monto no válido. | Media | Bajo | El monto se normaliza quitando "$", puntos y espacios antes de validarlo. | Manual CP21 | Krhisna Oyanedel | Corregido |
| D10 | CP23 | F04, F09 | 1.0 | Registrar una orden y comparar la hora guardada con la del servidor. | Fecha y hora iguales a la del servidor. | La propiedad `hibernate.jdbc.time_zone` podía desplazar las horas guardadas y alterar la duración de recepción a entrega. | Media | Medio | Se eliminó la propiedad; se usa la zona horaria del servidor. | `cp23TotalesCobrosYDuracionDelPeriodo` | Joaquin Nahuelpan | Cerrado (regresión aprobada el 13-12-2026) |
| D11 | CP31 | F04 | 1.1 | Abrir el tablero con muchas órdenes y revisar las sentencias SQL por solicitud. | Una consulta para todas las órdenes. | Por cada orden se consultaba aparte su vehículo, cliente y mecánico (problema N+1). | Media | Medio | `@EntityGraph` en las consultas del tablero e historial y `default_batch_fetch_size=25`. | `rendimiento_cp31.py` (consultas de tablero) | Joaquin Nahuelpan | Cerrado (CP31 aprobado el 13-12-2026) |
| D12 | CP31 | F09 | 1.1 | Consultar indicadores de un período con cientos de órdenes. | Cantidad de consultas independiente del número de órdenes. | Se ejecutaban tres consultas por cada orden del período. | Media | Medio | Presupuestos aprobados y pagos se obtienen agrupados en lotes de 900 órdenes. | `cp23...`, `cp25ServiciosSoloDeLaUltimaVersionAprobada`, `rendimiento_cp31.py` | Joaquin Nahuelpan | Cerrado (regresión aprobada el 13-12-2026) |
| D13 | CP30 | Transversal | 1.2 | Abrir cualquier formulario. | Campos con fondo blanco y buen contraste. | Los campos heredaban el fondo gris de la página. | Baja | Muy bajo | Fondo blanco explícito para campos y grupos de entrada. | Revisión visual | Krhisna Oyanedel | Corregido |
| D14 | CP30 | F04 | 1.2 | Abrir una orden en pantalla de computador. | Pestañas en una sola línea, con desplazamiento si no caben. | La última pestaña pasaba a una segunda línea. | Baja | Bajo | Pestañas sin salto de línea y con desplazamiento horizontal. | Revisión visual | Joaquin Nahuelpan | Corregido |
| D15 | CP30 | F08 | 1.2 | Ver un pago anulado en celular. | Solo el monto aparece tachado. | El tachado se aplicaba también a la etiqueta "Monto". | Baja | Muy bajo | El tachado se aplica solo al valor. | Revisión visual en celular | Krhisna Oyanedel | Corregido |
| D16 | CP30 | F04, F01 | 1.2 | Abrir el tablero en 1440 px de ancho y la pantalla de ingreso. | Las cinco columnas visibles y textos legibles. | La quinta columna quedaba cortada y el texto al pie del ingreso tenía bajo contraste. | Baja | Bajo | Ancho mínimo de columna ajustado y color de texto con mayor contraste. | Revisión visual | Krhisna Oyanedel | Corregido |
| D17 | CP26 | Script de pruebas (no afecta al sistema) | 1.2 | Ejecutar `python3 e2e_recorrido.py --visible` con el sistema iniciado en local (13-12-2026 15:02). | El script completa el formulario de nuevo cliente. | El paso 1 falló: el campo se buscaba por texto parcial ("RUT") y también coincidía con la navegación "Ruta", por lo que Playwright encontró dos elementos. | Media | Bajo | Todos los campos se buscan por su nombre exacto (`exact=True`). | Nueva ejecución de `e2e_recorrido.py` | Krhisna Oyanedel | Cerrado (ejecución del 13-12-2026 15:21) |
| D18 | CP26 | Script de pruebas (no afecta al sistema) | 1.2 | Ejecutar `python3 e2e_recorrido.py --visible` (13-12-2026 15:18). | El script confirma que el repuesto quedó en el presupuesto. | El paso 6 falló: la búsqueda de la celda "Filtro de aceite" por texto parcial también coincidió con la celda del botón "Quitar Filtro de aceite". El presupuesto sí se creó correctamente. | Media | Bajo | Todas las búsquedas por rol (botones, enlaces, celdas y títulos) usan el nombre exacto, igual que la corrección de D17. | Nueva ejecución de `e2e_recorrido.py` | Krhisna Oyanedel | Cerrado (ejecución del 13-12-2026 15:21) |
| D19 | CP26 | Script de pruebas (no afecta al sistema) | 1.2 | Ejecutar `python3 e2e_recorrido.py --movil --visible` (13-12-2026 15:23). | El script confirma que el repuesto quedó en el presupuesto, también en pantalla de celular. | El paso 6 falló por tiempo de espera: en celular la tabla se muestra como fichas y cada celda incluye su etiqueta en el nombre accesible ("Detalle Filtro de aceite"), por lo que la búsqueda por nombre exacto de celda no coincidía. Verificado con Chrome: la tabla conserva su estructura y el nombre con etiqueta es correcto para lectores de pantalla. | Media | Bajo | La verificación busca el texto visible dentro de la tabla, que es igual en computador y en celular. | Nueva ejecución de `e2e_recorrido.py --movil` | Krhisna Oyanedel | Cerrado (ejecución del 13-12-2026 15:31) |

## Regresión

Cada corrección quedó cubierta por una prueba automatizada o por una verificación visual. Para cerrar formalmente cada defecto, el revisor asignado (A revisa a B, B revisa a C y C revisa a A) ejecuta la prueba de regresión indicada y registra fecha y resultado en `docs/registro-pruebas.md`.
