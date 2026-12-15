"""CP31 Tiempo de respuesta: 100 consultas con cinco usuarios simultáneos y monitoreo de recursos.

Requiere el sistema iniciado con el perfil "rendimiento" (500 órdenes de prueba).
"""
import argparse
import csv
import random
import statistics
import threading
import time
from concurrent.futures import ThreadPoolExecutor
from datetime import date, datetime, timedelta
from pathlib import Path

import requests

from sesion import iniciar_sesion

UMBRAL_MS = 3000
SIN_RESULTADOS = "No hay clientes que coincidan con la búsqueda."
TIPOS = ("busqueda", "tablero", "seguimiento", "reportes")


def percentil(valores, p):
    if not valores:
        return 0
    ordenados = sorted(valores)
    indice = max(0, min(len(ordenados) - 1, round(p / 100 * len(ordenados)) - 1))
    return ordenados[indice]


class Monitor(threading.Thread):
    METRICAS = {
        "cpu_proceso": "process.cpu.usage",
        "memoria_heap_mb": "jvm.memory.used?tag=area:heap",
        "hilos": "jvm.threads.live",
        "conexiones_bd_activas": "hikaricp.connections.active",
    }

    def __init__(self, base, sesion):
        super().__init__(daemon=True)
        self.base = base
        self.sesion = sesion
        self.muestras = []
        self.detener = threading.Event()

    def leer(self, metrica):
        respuesta = self.sesion.get(f"{self.base}/actuator/metrics/{metrica}", timeout=10)
        if respuesta.status_code != 200:
            return None
        return respuesta.json()["measurements"][0]["value"]

    def run(self):
        while not self.detener.is_set():
            muestra = {"segundo": len(self.muestras)}
            for nombre, metrica in self.METRICAS.items():
                valor = self.leer(metrica)
                if valor is not None and nombre == "memoria_heap_mb":
                    valor = valor / 1024 / 1024
                if valor is not None and nombre == "cpu_proceso":
                    valor = valor * 100
                muestra[nombre] = round(valor, 1) if valor is not None else None
            self.muestras.append(muestra)
            self.detener.wait(1)


def main():
    parametros = argparse.ArgumentParser(description=__doc__)
    parametros.add_argument("--base", default="http://localhost:8080")
    parametros.add_argument("--clave", default="Taller2026")
    parametros.add_argument("--enlace", required=True,
                            help="URL de seguimiento guardada en datos/archivos/enlace-rendimiento.txt")
    parametros.add_argument("--usuarios", type=int, default=5)
    parametros.add_argument("--busqueda",
                            help="Texto fijo para la búsqueda de clientes; sin él se buscan las patentes RZ0000 a RZ0249 del perfil rendimiento")
    args = parametros.parse_args()
    base = args.base.rstrip("/")

    hoy = date.today()
    rutas = {
        "busqueda": lambda: f"{base}/clientes?q={args.busqueda or f'RZ{random.randint(0, 249):04d}'}",
        "tablero": lambda: f"{base}/ordenes",
        "seguimiento": lambda: args.enlace,
        "reportes": lambda: f"{base}/indicadores?desde={hoy - timedelta(days=90)}&hasta={hoy}",
    }
    perfiles = {"busqueda": "recepcion", "tablero": "recepcion", "seguimiento": None, "reportes": "admin"}

    sesiones = []
    for _ in range(args.usuarios):
        sesiones.append({
            "recepcion": iniciar_sesion(base, "recepcion", args.clave),
            "admin": iniciar_sesion(base, "admin", args.clave),
            None: requests.Session(),
        })

    def ejecutar(numero, tipo, sesion):
        url = rutas[tipo]()
        inicio = time.perf_counter()
        try:
            respuesta = sesion[perfiles[tipo]].get(url, timeout=30)
            estado = respuesta.status_code
            correcto_http = (estado == 200 and "/login" not in respuesta.url
                             and SIN_RESULTADOS not in respuesta.text)
        except Exception:
            estado = "error"
            correcto_http = False
        milisegundos = round((time.perf_counter() - inicio) * 1000)
        return {"numero": numero, "tipo": tipo, "estado": estado, "ms": milisegundos,
                "correcto": correcto_http and milisegundos <= UMBRAL_MS}

    for tipo in TIPOS:
        for sesion in sesiones:
            ejecutar(0, tipo, sesion)

    plan = [tipo for tipo in TIPOS for _ in range(25)]
    random.shuffle(plan)

    monitor = Monitor(base, sesiones[0]["admin"])
    monitor.start()
    inicio_total = time.perf_counter()
    with ThreadPoolExecutor(max_workers=args.usuarios) as grupo:
        futuros = [grupo.submit(ejecutar, i + 1, tipo, sesiones[i % args.usuarios]) for i, tipo in enumerate(plan)]
        resultados = [f.result() for f in futuros]
    duracion = time.perf_counter() - inicio_total
    time.sleep(1)
    monitor.detener.set()
    monitor.join()

    marca = datetime.now().strftime("%Y%m%d-%H%M%S")
    carpeta = Path(__file__).parent / "resultados"
    carpeta.mkdir(exist_ok=True)
    with open(carpeta / f"cp31-solicitudes-{marca}.csv", "w", newline="", encoding="utf-8") as archivo:
        escritor = csv.DictWriter(archivo, fieldnames=["numero", "tipo", "estado", "ms", "correcto"])
        escritor.writeheader()
        escritor.writerows(sorted(resultados, key=lambda r: r["numero"]))
    if monitor.muestras:
        with open(carpeta / f"cp31-recursos-{marca}.csv", "w", newline="", encoding="utf-8") as archivo:
            escritor = csv.DictWriter(archivo, fieldnames=list(monitor.muestras[0].keys()))
            escritor.writeheader()
            escritor.writerows(monitor.muestras)

    correctas = sum(r["correcto"] for r in resultados)
    informe = [
        "# CP31 Tiempo de respuesta",
        "",
        f"- Fecha: {datetime.now():%d-%m-%Y %H:%M:%S}",
        f"- Sistema: {base}",
        f"- Usuarios simultáneos: {args.usuarios}; solicitudes medidas: {len(resultados)} (tras calentamiento)",
        f"- Duración total: {duracion:.1f} s; rendimiento: {len(resultados) / duracion:.1f} solicitudes por segundo",
        f"- Correctas en {UMBRAL_MS} ms o menos: {correctas} de {len(resultados)}",
        f"- Resultado E5 (al menos 95): {'CUMPLE' if correctas >= 95 else 'NO CUMPLE'}",
        "",
        "| Consulta | Solicitudes | Mediana (ms) | Percentil 95 (ms) | Máximo (ms) | Errores |",
        "|---|---|---|---|---|---|",
    ]
    for tipo in TIPOS:
        del_tipo = [r for r in resultados if r["tipo"] == tipo]
        tiempos = [r["ms"] for r in del_tipo]
        errores = sum(1 for r in del_tipo if r["estado"] != 200)
        informe.append(f"| {tipo} | {len(del_tipo)} | {statistics.median(tiempos):.0f} | "
                       f"{percentil(tiempos, 95)} | {max(tiempos)} | {errores} |")

    if monitor.muestras:
        def pico(campo):
            valores = [m[campo] for m in monitor.muestras if m.get(campo) is not None]
            return (max(valores), round(statistics.mean(valores), 1)) if valores else ("s/d", "s/d")
        informe += ["", "| Recurso | Máximo | Promedio |", "|---|---|---|"]
        for campo, etiqueta in [("cpu_proceso", "CPU del proceso (%)"), ("memoria_heap_mb", "Memoria heap (MB)"),
                                ("hilos", "Hilos activos"), ("conexiones_bd_activas", "Conexiones BD activas")]:
            maximo, promedio = pico(campo)
            informe.append(f"| {etiqueta} | {maximo} | {promedio} |")

    salida = carpeta / f"cp31-{marca}.md"
    salida.write_text("\n".join(informe) + "\n", encoding="utf-8")
    print("\n".join(informe))
    print(f"\nInforme y datos guardados en {carpeta}")
    return correctas >= 95


if __name__ == "__main__":
    raise SystemExit(0 if main() else 1)
