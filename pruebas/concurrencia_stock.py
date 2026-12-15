"""CP16 Consumos simultáneos: dos sesiones intentan consumir la última unidad al mismo tiempo."""
import argparse
import re
import threading
import time
from datetime import datetime
from pathlib import Path

from sesion import enviar_formulario, iniciar_sesion, token_csrf


def main():
    parametros = argparse.ArgumentParser(description=__doc__)
    parametros.add_argument("--base", default="http://localhost:8080")
    parametros.add_argument("--clave", default="Taller2026", help="Contraseña de admin y recepcion")
    args = parametros.parse_args()
    base = args.base.rstrip("/")

    admin = iniciar_sesion(base, "admin", args.clave)
    recepcion = iniciar_sesion(base, "recepcion", args.clave)

    tablero = recepcion.get(f"{base}/ordenes", timeout=30).text
    ordenes = re.findall(r'href="/ordenes/(\d+)"', tablero)
    if not ordenes:
        raise SystemExit("No hay órdenes abiertas. Registre una orden antes de ejecutar la prueba.")
    orden_id = ordenes[0]

    codigo = "CP16-" + datetime.now().strftime("%H%M%S")
    creado = enviar_formulario(admin, f"{base}/inventario/nuevo", f"{base}/inventario/nuevo", {
        "codigo": codigo, "nombre": "Repuesto prueba concurrencia", "stockMinimo": "0", "precioVenta": "1000"})
    repuesto_id = re.search(r"/inventario/(\d+)", creado.url).group(1)
    enviar_formulario(admin, f"{base}/inventario/{repuesto_id}", f"{base}/inventario/{repuesto_id}/entradas",
                      {"cantidad": "1", "motivo": "Preparación CP16"})

    pagina_orden_a = admin.get(f"{base}/ordenes/{orden_id}", timeout=30).text
    pagina_orden_b = recepcion.get(f"{base}/ordenes/{orden_id}", timeout=30).text
    solicitudes = [
        (admin, token_csrf(pagina_orden_a)),
        (recepcion, token_csrf(pagina_orden_b)),
    ]
    barrera = threading.Barrier(len(solicitudes))
    resultados = []

    def consumir(sesion, csrf):
        barrera.wait()
        inicio = time.perf_counter()
        respuesta = sesion.post(f"{base}/ordenes/{orden_id}/consumos", data={
            "repuestoId": repuesto_id, "cantidad": "1", "motivo": "CP16", "_csrf": csrf}, timeout=30)
        resultados.append((respuesta.status_code, round((time.perf_counter() - inicio) * 1000)))

    hilos = [threading.Thread(target=consumir, args=s) for s in solicitudes]
    for hilo in hilos:
        hilo.start()
    for hilo in hilos:
        hilo.join()

    detalle = admin.get(f"{base}/inventario/{repuesto_id}", timeout=30).text
    stock = int(re.search(r'class="valor"[^>]*>\s*(-?\d+)\s*<', detalle).group(1))
    consumos = len(re.findall(r">Consumo<", detalle))

    aprobado = stock == 0 and consumos == 1
    informe = [
        "# CP16 Consumos simultáneos",
        "",
        f"- Fecha: {datetime.now():%d-%m-%Y %H:%M:%S}",
        f"- Sistema: {base}",
        f"- Orden usada: {orden_id}; repuesto {codigo} con stock inicial 1",
        f"- Solicitudes simultáneas: {len(resultados)} (estado HTTP y milisegundos: {resultados})",
        f"- Stock final: {stock}",
        f"- Consumos registrados: {consumos}",
        f"- Resultado: {'APROBADO' if aprobado else 'RECHAZADO'} (esperado: stock 0 y un solo consumo)",
    ]
    salida = Path(__file__).parent / "resultados" / f"cp16-{datetime.now():%Y%m%d-%H%M%S}.md"
    salida.parent.mkdir(exist_ok=True)
    salida.write_text("\n".join(informe) + "\n", encoding="utf-8")
    print("\n".join(informe))
    print(f"\nInforme guardado en {salida}")
    return aprobado


if __name__ == "__main__":
    raise SystemExit(0 if main() else 1)
