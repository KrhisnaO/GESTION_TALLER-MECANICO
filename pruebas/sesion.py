import re

import requests

PATRON_CSRF = re.compile(r'name="_csrf"\s+value="([^"]+)"')


def token_csrf(html):
    coincidencia = PATRON_CSRF.search(html)
    if not coincidencia:
        raise RuntimeError("No se encontró el token CSRF en la página")
    return coincidencia.group(1)


def iniciar_sesion(base, usuario, clave):
    sesion = requests.Session()
    pagina = sesion.get(f"{base}/login", timeout=30)
    respuesta = sesion.post(
        f"{base}/login",
        data={"username": usuario, "password": clave, "_csrf": token_csrf(pagina.text)},
        timeout=30,
    )
    if "/login" in respuesta.url:
        raise RuntimeError(f"No fue posible iniciar sesión como {usuario}")
    return sesion


def enviar_formulario(sesion, url_formulario, url_destino, datos):
    pagina = sesion.get(url_formulario, timeout=30)
    pagina.raise_for_status()
    datos = dict(datos)
    datos["_csrf"] = token_csrf(pagina.text)
    return sesion.post(url_destino, data=datos, timeout=30)
