# Cambios respecto del documento de la Experiencia 1

El sistema se construyó según el documento de la Experiencia 1 (Grupo 8). Este registro reúne todo lo que difiere del documento o se agregó a él, con su motivo. Lo que no aparece aquí se implementó tal como está descrito.

| Tipo | Elementos |
|---|---|
| Cambios respecto de lo descrito | C1 copia cifrada del enlace, C3 publicación en Azure, C4 Oracle Autonomous en la nube, C5 herramientas de prueba de carga |
| Correcciones para cumplir el documento | C2 tabla de roles |
| Agregados que no estaban en el documento | A1 a A9 |
| Se mantiene igual | C6 arquitectura monolítica modular |

## C1. Copia cifrada del enlace del cliente (F07)

**Qué dice el documento.** "Administración emitirá enlaces por orden con vencimiento y revocación, compartidos manualmente por recepción. El token será aleatorio, almacenado como hash y excluido de logs."

**Qué se implementó.**

| Requisito | Implementación |
|---|---|
| Token aleatorio | 32 bytes de `SecureRandom` (256 bits) |
| Almacenado como hash | Se guarda el hash SHA-256 (`token_hash`). El acceso del cliente se valida solo con ese hash |
| Excluido de logs | El token no se escribe en registros ni en la auditoría |
| Vencimiento y revocación | 7 días por defecto; revocación inmediata; un solo enlace activo por orden |
| Cambio | Además del hash, se guarda una copia del token cifrada con AES-256-GCM (`token_cifrado`) |

**Por qué.** El documento pide que administración emita el enlace y que recepción lo comparta. Un hash no se puede revertir: si solo se guarda el hash, el enlace existe únicamente en la pantalla de administración al momento de emitirlo, y recepción no tiene forma de verlo después. Este problema se registró como defecto D02 (gravedad Alta) durante la revisión del recorrido completo.

**Alternativas evaluadas.**

| Alternativa | Motivo para descartarla |
|---|---|
| Solo hash; administración comparte el enlace | Contradice que recepción comparte el enlace |
| Solo hash; recepción también emite enlaces | Contradice que solo administración emite enlaces |
| Guardar el token en texto plano | Una copia de la base expondría todos los enlaces vigentes |

**Resguardos.** La clave de cifrado (`TALLER_CLAVE_ENLACES`) no está en la base ni en el repositorio: se entrega como variable de entorno o secreto de Azure. Una copia de la base por sí sola no permite abrir ningún enlace. Si la clave se perdiera, recepción deja de ver los enlaces ya emitidos, pero el acceso de los clientes sigue funcionando, porque se valida con el hash.

**Evidencia.** `CifradoEnlacesTest`, CP17 y CP18 en `FlujoOrdenTest`, y el paso 10 de la prueba E2E (CP26).

**Estado.** Se informa al docente para su aprobación, como se hizo con los ajustes anteriores de F07 y F09.

## C2. Roles como tabla del modelo lógico (corregido)

El diseño lógico del documento incluye una tabla de roles. La primera versión guardaba el rol como texto en la tabla de usuarios. Se corrigió para cumplir el documento: la tabla `ROL` contiene los tres perfiles (Administración, Recepción y Mecánico) y `USUARIO.ROL` es una clave foránea hacia ella. La interfaz muestra el nombre del perfil desde esa tabla. No queda diferencia con el documento.

## C3. Despliegue en Azure

El documento no comprometía publicar el sistema en internet ("Si se expone el entorno, se usará HTTPS"). La pauta de la semana 8 pide el sistema accesible en la nube, por lo que se publica en Azure Container Apps, que entrega HTTPS. La guía está en `docs/despliegue-azure.md`.

## C4. Oracle Autonomous en la nube

El documento indica Oracle Database y SQL Developer, sin precisar dónde. Se usa Oracle Autonomous Database del grupo en Oracle Cloud (Santiago), con un usuario propio `TALLER` y conexión cifrada mediante wallet. Motivo: el sistema publicado necesita una base accesible desde la nube. Guía: `docs/oracle-autonomous.md`.

## C5. Herramientas de prueba de carga

El documento propone JMeter para concurrencia y tiempos. Se usaron scripts propios en Python (`pruebas/concurrencia_stock.py` y `pruebas/rendimiento_cp31.py`) que ejecutan exactamente los escenarios CP16 y CP31 y además leen CPU, memoria, hilos y conexiones desde Spring Boot Actuator. Motivo: permiten repetir la medición con un solo comando y guardar el informe junto al proyecto. El documento lo planteaba como propuesta, no como requisito.

## C6. Arquitectura

El documento aprobado define una arquitectura monolítica modular por capas, y así se construyó. Cada función F01 a F09 tiene su propio controlador y servicio, por lo que el sistema puede separarse en servicios si el curso lo exige.

## Agregados que no estaban en el documento

### A1. Rutas de consulta `/api` y colección de Postman

Rutas de solo lectura (`/api/base-datos`, `/api/ordenes`, `/api/clientes`, `/api/inventario`, `/api/indicadores`) para verificar con Postman que el sistema lee la base Oracle desplegada. Solo responden a Administración con autenticación básica, no modifican datos ni exponen tokens o notas internas. Colección en `postman/` con 16 verificaciones (aprobadas en Azure el 14-12-2026).

### A2. Compartir el enlace por WhatsApp o correo

El documento dice que recepción comparte el enlace manualmente. Se agregaron botones que abren WhatsApp o el correo con el mensaje y el enlace ya escritos; recepción decide si lo envía. No se envían mensajes automáticos, como exige el documento.

### A3. Un solo enlace activo por orden

Al emitir un enlace nuevo se revocan los anteriores de la misma orden, para que siempre se sepa cuál es el acceso vigente del cliente.

### A4. Seguridad adicional

| Agregado | Motivo |
|---|---|
| Tipo de foto verificado por el contenido del archivo (firma JPG o PNG), no por la extensión | Impide subir otro tipo de archivo renombrado como imagen (D08) |
| Bloqueo de la orden al registrar un pago | Dos pagos simultáneos no pueden superar el saldo |
| Botones que se desactivan después del primer clic | Evita registrar dos veces el mismo pago (D03) |
| Credenciales de Oracle y clave de cifrado como secretos de Azure | No quedan visibles en la configuración ni en el repositorio |

### A5. Optimización del rendimiento

Carga conjunta de datos en el tablero, consultas agrupadas en los indicadores, carga por lotes, compresión, caché del navegador y recursos de la interfaz servidos desde el propio sistema (O1 a O9 en `docs/optimizacion-rendimiento.md`). Se agregaron porque las mediciones de CP31 mostraron consultas repetidas por cada orden (D11 y D12).

### A6. Monitoreo

Spring Boot Actuator entrega el estado de salud (incluida la conexión a Oracle), métricas y tiempos de respuesta. Azure lo usa para reiniciar la aplicación si deja de responder.

### A7. Pruebas automatizadas adicionales

| Agregado | Uso |
|---|---|
| Prueba de extremo a extremo con Playwright (`pruebas/e2e_recorrido.py`) | Recorre CP26 en computador y celular; el documento solo comprometía recorridos manuales |
| Cobertura con JaCoCo | 58 % de líneas, 54 % de instrucciones y 43 % de ramas (14-12-2026) |
| Datos de rendimiento (perfil `rendimiento`) | Carga las 500 órdenes del escenario CP31 |

### A8. Datos de demostración

Usuarios por perfil, 23 clientes, 28 vehículos y 22 órdenes ficticias en todas las etapas, con diagnósticos, presupuestos y pagos, para que el docente pueda revisar cada función. Los RUT agregados parten en 30.000.101 para no coincidir con personas reales.

### A9. Interfaz

El documento pide Bootstrap con diseño adaptable. Además se agregaron: tablero de órdenes por etapa, recorrido visual del estado de la orden, avisos de confirmación, confirmación antes de acciones irreversibles y tablas que en celular se muestran como fichas.
