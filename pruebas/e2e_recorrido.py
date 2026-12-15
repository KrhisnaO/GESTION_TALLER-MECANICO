"""CP26 Recorrido completo por la interfaz, con capturas y tiempos de cada paso.

Usa los usuarios de demostración (admin, recepcion, mecanico1) y crea datos nuevos en cada ejecución.
"""
import argparse
import random
import re
import time
from datetime import datetime
from pathlib import Path

from playwright.sync_api import expect, sync_playwright

COMBUSTIBLE = "1/2"
SERVICIO = "Cambio de aceite y filtro"
REPUESTO = "Filtro de aceite"
MECANICO = "Rodrigo Vergara Muñoz"


def seleccionar(lista, texto):
    valor = lista.locator("option", has_text=texto).first.get_attribute("value")
    lista.select_option(valor)


def rut_valido():
    cuerpo = str(random.randint(15_000_000, 29_999_999))
    suma, factor = 0, 2
    for digito in reversed(cuerpo):
        suma += int(digito) * factor
        factor = 2 if factor == 7 else factor + 1
    resto = 11 - suma % 11
    return f"{cuerpo}-{'0' if resto == 11 else 'K' if resto == 10 else resto}"


class Recorrido:
    def __init__(self, navegador, base, clave, carpeta, movil, pausa):
        self.navegador = navegador
        self.pausa = pausa
        self.base = base
        self.clave = clave
        self.carpeta = carpeta
        self.movil = movil
        self.pasos = []

    def contexto(self):
        if self.movil:
            return self.navegador.new_context(viewport={"width": 390, "height": 844}, is_mobile=True, has_touch=True)
        return self.navegador.new_context(viewport={"width": 1366, "height": 860})

    def ingresar(self, usuario):
        pagina = self.contexto().new_page()
        pagina.goto(f"{self.base}/login")
        pagina.get_by_label("Usuario", exact=True).fill(usuario)
        pagina.get_by_label("Contraseña", exact=True).fill(self.clave)
        pagina.get_by_role("button", name="Ingresar", exact=True).click()
        expect(pagina).not_to_have_url(re.compile(r"/login"))
        return pagina

    def paso(self, nombre, pagina, accion):
        pagina.bring_to_front()
        inicio = time.perf_counter()
        error = None
        try:
            accion()
        except Exception as excepcion:
            error = str(excepcion).splitlines()[0]
        milisegundos = round((time.perf_counter() - inicio) * 1000)
        pagina.wait_for_timeout(self.pausa)
        numero = len(self.pasos) + 1
        captura = self.carpeta / f"{numero:02d}-{re.sub(r'[^a-z0-9]+', '-', nombre.lower()).strip('-')}.png"
        pagina.screenshot(path=str(captura), full_page=True)
        self.pasos.append({"numero": numero, "nombre": nombre, "ms": milisegundos, "error": error, "captura": captura.name})
        estado = "OK" if error is None else f"FALLA: {error}"
        print(f"{numero:02d}. {nombre}: {estado} ({milisegundos} ms)")
        if error:
            raise SystemExit(1)

    def pestana(self, pagina, nombre):
        pagina.get_by_role("tab", name=re.compile(f"^{nombre}")).click()

    def ejecutar(self):
        patente = f"QA{random.randint(1000, 9999)}"
        recepcion = self.ingresar("recepcion")

        def registrar_cliente():
            recepcion.goto(f"{self.base}/clientes/nuevo")
            recepcion.get_by_label("RUT", exact=True).fill(rut_valido())
            recepcion.get_by_label("Nombre o razón social", exact=True).fill("Daniela Morales Castro")
            recepcion.get_by_label("Teléfono", exact=True).fill("+56 9 1234 5678")
            recepcion.get_by_role("button", name="Guardar cliente", exact=True).click()
            expect(recepcion.get_by_text("Cliente registrado")).to_be_visible()

        def registrar_vehiculo():
            recepcion.get_by_role("link", name="Agregar vehículo", exact=True).click()
            recepcion.get_by_label("Patente", exact=True).fill(patente)
            recepcion.get_by_label("Marca", exact=True).fill("Kia")
            recepcion.get_by_label("Modelo", exact=True).fill("Rio")
            recepcion.get_by_label("Año", exact=True).fill("2019")
            recepcion.get_by_role("button", name="Guardar vehículo", exact=True).click()
            expect(recepcion.get_by_text("Vehículo registrado")).to_be_visible()

        def recibir_vehiculo():
            recepcion.get_by_role("link", name="Recibir", exact=True).click()
            recepcion.get_by_label("Motivo de ingreso", exact=True).fill("Mantención preventiva y ruido en frenos")
            recepcion.get_by_label("Kilometraje", exact=True).fill("65400")
            recepcion.get_by_label("Nivel de combustible", exact=True).select_option(label=COMBUSTIBLE)
            recepcion.get_by_label("Mecánico asignado", exact=True).select_option(label=MECANICO)
            recepcion.get_by_role("button", name="Registrar orden", exact=True).click()
            expect(recepcion).to_have_url(re.compile(r"/ordenes/\d+"))

        self.paso("Recepción registra cliente", recepcion, registrar_cliente)
        self.paso("Recepción registra vehículo", recepcion, registrar_vehiculo)
        self.paso("Recepción recibe el vehículo", recepcion, recibir_vehiculo)
        url_orden = re.sub(r"#.*$", "", recepcion.url)

        mecanico = self.ingresar("mecanico1")

        def diagnosticar():
            mecanico.goto(url_orden)
            mecanico.get_by_role("button", name="Pasar a en diagnóstico", exact=True).click()
            self.pestana(mecanico, "Diagnóstico y presupuesto")
            mecanico.get_by_label("Nuevo diagnóstico", exact=True).fill("Pastillas delanteras bajo el mínimo; aceite fuera de su vida útil.")
            mecanico.get_by_role("button", name="Guardar diagnóstico", exact=True).click()
            expect(mecanico.get_by_text("Diagnóstico registrado")).to_be_visible()

        def nota_interna():
            self.pestana(mecanico, "Avances y fotos")
            mecanico.get_by_label("Nueva nota", exact=True).fill("Se revisaron frenos y niveles. Se espera aprobación del presupuesto.")
            mecanico.get_by_role("button", name="Guardar nota", exact=True).click()
            expect(mecanico.get_by_text("Nota guardada")).to_be_visible()

        self.paso("Mecánico inicia diagnóstico", mecanico, diagnosticar)
        self.paso("Mecánico registra nota interna", mecanico, nota_interna)

        def preparar_presupuesto():
            recepcion.goto(url_orden)
            self.pestana(recepcion, "Diagnóstico y presupuesto")
            recepcion.get_by_role("button", name="Crear presupuesto", exact=True).click()
            seleccionar(recepcion.get_by_label("Servicio", exact=True), SERVICIO)
            recepcion.get_by_role("button", name="Agregar servicio", exact=True).click()
            seleccionar(recepcion.get_by_label("Repuesto", exact=True), REPUESTO)
            recepcion.get_by_role("button", name="Agregar repuesto", exact=True).click()
            expect(recepcion.locator("table").get_by_text(REPUESTO, exact=True)).to_be_visible()

        self.paso("Recepción prepara presupuesto", recepcion, preparar_presupuesto)
        url_presupuesto = recepcion.url

        admin = self.ingresar("admin")

        def autorizar():
            admin.goto(url_presupuesto)
            admin.get_by_role("button", name="Autorizar y enviar al cliente", exact=True).click()
            admin.get_by_role("button", name="Autorizar y enviar", exact=True).click()
            expect(admin.get_by_text("Presupuesto autorizado")).to_be_visible()

        enlace = {}

        def emitir_enlace():
            admin.goto(url_orden)
            self.pestana(admin, "Cliente")
            admin.get_by_role("button", name="Emitir enlace privado", exact=True).click()
            self.pestana(admin, "Cliente")
            enlace["url"] = admin.locator("#enlace-cliente").input_value()
            assert "/seguimiento/" in enlace["url"]

        self.paso("Administración autoriza el presupuesto", admin, autorizar)
        self.paso("Administración emite el enlace del cliente", admin, emitir_enlace)

        def publicar_nota():
            recepcion.goto(url_orden)
            self.pestana(recepcion, "Avances y fotos")
            recepcion.get_by_role("button", name="Publicar al cliente", exact=True).first.click()
            expect(recepcion.get_by_text("Nota publicada para el cliente")).to_be_visible()

        def ver_enlace_recepcion():
            recepcion.goto(url_orden)
            self.pestana(recepcion, "Cliente")
            expect(recepcion.get_by_role("link", name="Enviar por WhatsApp", exact=True)).to_be_visible()

        self.paso("Recepción publica la nota", recepcion, publicar_nota)
        self.paso("Recepción ve el enlace para compartir", recepcion, ver_enlace_recepcion)

        cliente = self.contexto().new_page()

        def aprobar():
            cliente.goto(enlace["url"])
            expect(cliente.get_by_text("Se revisaron frenos y niveles")).to_be_visible()
            cliente.get_by_label("Revisé el presupuesto completo").check()
            cliente.get_by_role("button", name="Aprobar presupuesto", exact=True).click()
            expect(cliente.get_by_text("Presupuesto aprobado")).to_be_visible()

        self.paso("Cliente revisa avance y aprueba", cliente, aprobar)

        def reparar():
            mecanico.goto(url_orden)
            mecanico.get_by_role("button", name="Pasar a en reparación", exact=True).click()
            expect(mecanico.get_by_text("Estado actualizado")).to_be_visible()

        def consumir_repuesto():
            recepcion.goto(url_orden)
            self.pestana(recepcion, "Repuestos")
            seleccionar(recepcion.get_by_label("Registrar consumo", exact=True), REPUESTO)
            recepcion.get_by_role("button", name="Registrar", exact=True).click()
            expect(recepcion.get_by_text("Consumo registrado")).to_be_visible()

        def control_y_lista():
            mecanico.goto(url_orden)
            mecanico.get_by_role("button", name="Registrar control", exact=True).click()
            expect(mecanico.get_by_text("Control de calidad registrado")).to_be_visible()
            mecanico.get_by_role("button", name="Pasar a lista para entrega", exact=True).click()
            expect(mecanico.get_by_text("Estado actualizado")).to_be_visible()

        self.paso("Mecánico inicia la reparación", mecanico, reparar)
        self.paso("Recepción registra consumo de repuesto", recepcion, consumir_repuesto)
        self.paso("Mecánico registra control y deja la orden lista", mecanico, control_y_lista)

        def cobrar_y_entregar():
            recepcion.goto(url_orden)
            self.pestana(recepcion, "Pagos")
            saldo = recepcion.locator(".resumen-montos .pendiente strong").inner_text()
            recepcion.get_by_label("Monto", exact=True).fill(re.sub(r"\D", "", saldo))
            recepcion.get_by_role("button", name="Registrar pago", exact=True).click()
            expect(recepcion.get_by_text("Pago registrado")).to_be_visible()
            recepcion.get_by_role("button", name="Pasar a entregada", exact=True).click()
            expect(recepcion.get_by_text("Estado actualizado a Entregada")).to_be_visible()

        def revisar_indicadores():
            admin.goto(f"{self.base}/indicadores")
            expect(admin.get_by_role("heading", name="Cobros del período", exact=True)).to_be_visible()

        self.paso("Recepción cobra y entrega el vehículo", recepcion, cobrar_y_entregar)
        self.paso("Administración revisa indicadores", admin, revisar_indicadores)
        return patente


def main():
    parametros = argparse.ArgumentParser(description=__doc__)
    parametros.add_argument("--base", default="http://localhost:8080")
    parametros.add_argument("--clave", default="Taller2026")
    parametros.add_argument("--movil", action="store_true", help="Ejecutar con pantalla de celular")
    parametros.add_argument("--visible", action="store_true", help="Mostrar el navegador durante la prueba")
    parametros.add_argument("--lento", type=int, nargs="?", const=800, default=0, metavar="MS",
                            help="Espera entre acciones para seguir la prueba a la vista (800 ms si no se indica valor)")
    args = parametros.parse_args()

    marca = datetime.now().strftime("%Y%m%d-%H%M%S")
    carpeta = Path(__file__).parent / "resultados" / f"cp26-{'movil' if args.movil else 'computador'}-{marca}"
    carpeta.mkdir(parents=True, exist_ok=True)

    with sync_playwright() as p:
        navegador = p.chromium.launch(headless=not args.visible, slow_mo=args.lento)
        recorrido = Recorrido(navegador, args.base.rstrip("/"), args.clave, carpeta, args.movil, args.lento * 2)
        try:
            patente = recorrido.ejecutar()
            resultado = f"APROBADO (vehículo {patente})"
        except SystemExit:
            resultado = "RECHAZADO"
        finally:
            navegador.close()

    informe = [
        "# CP26 Recorrido completo",
        "",
        f"- Fecha: {datetime.now():%d-%m-%Y %H:%M:%S}",
        f"- Sistema: {args.base}",
        f"- Pantalla: {'celular 390x844' if args.movil else 'computador 1366x860'}",
        f"- Resultado: {resultado}",
        "",
        "| Paso | Acción | Tiempo (ms) | Resultado | Captura |",
        "|---|---|---|---|---|",
    ]
    for paso in recorrido.pasos:
        informe.append(f"| {paso['numero']} | {paso['nombre']} | {paso['ms']} | "
                       f"{'OK' if paso['error'] is None else paso['error']} | {paso['captura']} |")
    (carpeta / "informe.md").write_text("\n".join(informe) + "\n", encoding="utf-8")
    print(f"\nResultado: {resultado}. Informe y capturas en {carpeta}")
    return resultado.startswith("APROBADO")


if __name__ == "__main__":
    raise SystemExit(0 if main() else 1)
