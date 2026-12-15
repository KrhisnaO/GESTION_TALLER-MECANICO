# Pruebas del sistema

Esta carpeta contiene las pruebas que se ejecutan contra el sistema en funcionamiento. Las pruebas unitarias y de integración están en `src/test/java` y se ejecutan con Maven.

| Prueba | Caso del plan | Tipo | Herramienta |
|---|---|---|---|
| `mvn test` | CP02, CP04, CP06, CP08, CP09, CP11 a CP15, CP17, CP18, CP20 a CP25, regresión de defectos | Automatizada, unitaria e integración | JUnit 5, Spring Boot Test, MockMvc, JaCoCo |
| `e2e_recorrido.py` | CP26 Recorrido completo (computador y celular) | Automatizada, interfaz | Playwright |
| `concurrencia_stock.py` | CP16 Consumos simultáneos | Automatizada, concurrencia | Python requests |
| `rendimiento_cp31.py` | CP31 Tiempo de respuesta y consumo de recursos | Automatizada, rendimiento | Python requests y Spring Boot Actuator |

Los resultados se guardan en `pruebas/resultados/` con fecha y hora. Esos archivos son la evidencia de ejecución para el informe.

## 1. Pruebas unitarias y de integración

```bash
mvn test
```

- Resultado por prueba: `target/surefire-reports/`
- Cobertura de código: abrir `target/site/jacoco/index.html`

## 2. Preparar Python

```bash
cd pruebas
python -m venv .venv
.venv\Scripts\activate        # Windows
source .venv/bin/activate     # macOS o Linux
pip install -r requirements.txt
playwright install chromium
```

## 3. Recorrido completo (CP26)

Inicie el sistema en otra terminal con `mvn spring-boot:run` y ejecute:

```bash
python e2e_recorrido.py
python e2e_recorrido.py --movil
```

Agregue `--visible` para ver el navegador mientras avanza y `--lento` para seguirlo a una velocidad controlada (por defecto 800 ms entre acciones; puede indicar otro valor, por ejemplo `--lento 1500`). Cada usuario actúa en su propia ventana, que pasa al frente en su turno. Cada paso deja una captura y el tiempo que tardó.

Para una demostración, use `python3 e2e_recorrido.py --visible --lento`. Para medir tiempos, ejecute sin `--lento`, ya que la espera se suma al tiempo de cada paso.

## 4. Consumos simultáneos (CP16)

Con el sistema iniciado y al menos una orden abierta:

```bash
python concurrencia_stock.py
```

Resultado esperado: stock final 0 y un solo consumo registrado.

## 5. Tiempo de respuesta y recursos (CP31)

Inicie el sistema con 500 órdenes de prueba:

```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev,rendimiento
```

Al terminar de cargar, el enlace de seguimiento de prueba queda en `datos/archivos/enlace-rendimiento.txt`. Luego:

```bash
python3 rendimiento_cp31.py --enlace "URL_DEL_ARCHIVO"
```

El script hace un calentamiento, mide 100 consultas (25 de búsqueda de vehículos, 25 de tablero, 25 de seguimiento y 25 de reportes) con cinco usuarios simultáneos y registra cada segundo el uso de CPU, memoria, hilos y conexiones a la base de datos mediante Actuator. Meta E5: al menos 95 consultas correctas en 3 segundos o menos.

Con el perfil `rendimiento` el registro de la aplicación muestra, por cada solicitud, cuántas sentencias SQL se ejecutaron (`JDBC statements executed`). Sirve para comprobar la optimización de consultas.

Para medir contra Azure, cambie `--base` por la dirección pública, use un enlace emitido en ese sistema y agregue `--busqueda` con un texto que exista (por ejemplo, la patente `ABCD12` de los datos de demostración), porque allí no están las patentes RZ del perfil rendimiento. Registre en el informe el equipo, la red, la versión y la cantidad de órdenes de la base.

## 6. Demostración en video

`demostracion.sh` ejecuta las pruebas automatizadas en orden para grabarlas. Antes de cada una muestra los requisitos que verifica y espera Enter; el navegador se ve a velocidad controlada. Al final muestra la lista de requisitos verificados con su resultado (CUMPLE o NO CUMPLE):

1. Reglas de negocio y permisos de F01 a F09 (`mvn test`) y apertura del informe de cobertura.
2. Recorrido completo de una orden en el navegador (CP26).
3. Consumos simultáneos de inventario (CP16).
4. Tiempo de respuesta con 500 órdenes (CP31, criterio E5).
5. Sistema publicado en Azure con base Oracle, con la colección de Postman (opcional).

```bash
cd pruebas
./demostracion.sh
```

El script indica cuándo iniciar el sistema con el perfil `rendimiento` en otra terminal. Variables opcionales: `LENTO` (milisegundos entre acciones del navegador, por defecto 700) y `AZURE` (dirección pública, para ejecutar el paso 5, que requiere Node.js):

```bash
AZURE=https://taller-mecanico.blackhill-fb183111.eastus2.azurecontainerapps.io LENTO=900 ./demostracion.sh
```

Para ejecutar las pruebas contra el sistema publicado en Azure, indique `BASE` con la dirección pública, `ENLACE` con un enlace de seguimiento emitido en ese sistema y `BUSQUEDA` con un texto que exista (por ejemplo, la patente `ABCD12`). Contra Azure se omite `mvn test`, que prueba el código en el equipo y no el sistema publicado; el recorrido y CP16 crean datos ficticios en la base publicada (un cliente y vehículo de prueba y un repuesto CP16).

```bash
BASE=https://taller-mecanico.blackhill-fb183111.eastus2.azurecontainerapps.io ENLACE=URL_DEL_ENLACE BUSQUEDA=ABCD12 LENTO=2000 ./demostracion.sh
```

## 7. Pruebas manuales

Las pruebas manuales (CP01, CP03, CP05, CP07, CP10, CP19, CP27 a CP30) se registran en `docs/registro-pruebas.md` con fecha, ejecutor, resultado y evidencia.
