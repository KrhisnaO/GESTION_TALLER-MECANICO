(function () {
    "use strict";

    function iniciarMenu() {
        const menu = document.getElementById("menu-lateral");
        const boton = document.getElementById("abrir-menu");
        if (!menu || !boton) {
            return;
        }
        const cerrar = function () {
            menu.classList.remove("abierto");
            boton.setAttribute("aria-expanded", "false");
        };
        boton.addEventListener("click", function (evento) {
            evento.stopPropagation();
            const abierto = menu.classList.toggle("abierto");
            boton.setAttribute("aria-expanded", String(abierto));
        });
        document.addEventListener("click", function (evento) {
            if (menu.classList.contains("abierto") && !menu.contains(evento.target)) {
                cerrar();
            }
        });
        document.addEventListener("keydown", function (evento) {
            if (evento.key === "Escape") {
                cerrar();
            }
        });
    }

    function iniciarAvisos() {
        document.querySelectorAll(".aviso").forEach(function (aviso) {
            const cerrar = function () {
                aviso.remove();
            };
            const boton = aviso.querySelector(".btn-close");
            if (boton) {
                boton.addEventListener("click", cerrar);
            }
            setTimeout(cerrar, 6000);
        });
    }

    function iniciarConfirmaciones() {
        const elemento = document.getElementById("modal-confirmacion");
        if (!elemento || typeof bootstrap === "undefined") {
            return;
        }
        const modal = new bootstrap.Modal(elemento);
        const mensaje = elemento.querySelector("[data-mensaje]");
        const aceptar = elemento.querySelector("[data-aceptar]");
        let formularioPendiente = null;
        let botonPendiente = null;

        document.querySelectorAll("form[data-confirmar]").forEach(function (formulario) {
            formulario.addEventListener("submit", function (evento) {
                if (formulario.dataset.confirmado === "si") {
                    return;
                }
                if (!formulario.checkValidity()) {
                    return;
                }
                evento.preventDefault();
                formularioPendiente = formulario;
                botonPendiente = evento.submitter || null;
                mensaje.textContent = formulario.dataset.confirmar;
                aceptar.textContent = formulario.dataset.confirmarAccion || "Confirmar";
                modal.show();
            });
        });

        aceptar.addEventListener("click", function () {
            if (!formularioPendiente) {
                return;
            }
            formularioPendiente.dataset.confirmado = "si";
            modal.hide();
            if (botonPendiente && formularioPendiente.requestSubmit) {
                formularioPendiente.requestSubmit(botonPendiente);
            } else {
                formularioPendiente.submit();
            }
        });
    }

    function iniciarEnvioUnico() {
        document.querySelectorAll("form").forEach(function (formulario) {
            formulario.addEventListener("submit", function (evento) {
                if (evento.defaultPrevented || (formulario.method || "").toLowerCase() !== "post") {
                    return;
                }
                setTimeout(function () {
                    formulario.querySelectorAll("button[type=submit]").forEach(function (boton) {
                        boton.disabled = true;
                    });
                }, 0);
            });
        });
    }

    function iniciarPestanas() {
        const pestanas = document.querySelectorAll("[data-bs-toggle='tab']");
        if (pestanas.length === 0 || typeof bootstrap === "undefined") {
            return;
        }
        const ancla = window.location.hash ? document.getElementById(window.location.hash.substring(1)) : null;
        const panel = ancla ? ancla.closest(".tab-pane") : null;
        if (panel) {
            const objetivo = document.querySelector("[data-bs-toggle='tab'][data-bs-target='#" + panel.id + "']");
            if (objetivo) {
                bootstrap.Tab.getOrCreateInstance(objetivo).show();
            }
            if (ancla !== panel) {
                ancla.scrollIntoView();
            }
        }
        pestanas.forEach(function (pestana) {
            pestana.addEventListener("shown.bs.tab", function () {
                history.replaceState(null, "", pestana.dataset.bsTarget);
            });
        });
    }

    function iniciarCopiado() {
        document.querySelectorAll("[data-copiar]").forEach(function (boton) {
            boton.addEventListener("click", function () {
                const campo = document.getElementById(boton.dataset.copiar);
                if (!campo) {
                    return;
                }
                const texto = boton.querySelector("span");
                const original = texto ? texto.textContent : "";
                const confirmar = function () {
                    if (texto) {
                        texto.textContent = "Copiado";
                        setTimeout(function () {
                            texto.textContent = original;
                        }, 2000);
                    }
                };
                if (navigator.clipboard && window.isSecureContext) {
                    navigator.clipboard.writeText(campo.value).then(confirmar);
                } else {
                    campo.select();
                    document.execCommand("copy");
                    confirmar();
                }
            });
        });
    }

    function iniciarFiltroTablero() {
        const buscador = document.getElementById("filtro-tablero");
        if (!buscador) {
            return;
        }
        const fichas = document.querySelectorAll(".ficha[data-busqueda]");
        buscador.addEventListener("input", function () {
            const termino = buscador.value.trim().toLowerCase().replace(/[\s.·-]/g, "");
            fichas.forEach(function (ficha) {
                const coincide = termino === "" || ficha.dataset.busqueda.includes(termino);
                ficha.hidden = !coincide;
            });
            document.querySelectorAll(".columna").forEach(function (columna) {
                const visibles = columna.querySelectorAll(".ficha:not([hidden])").length;
                const contador = columna.querySelector(".contador");
                if (contador) {
                    contador.textContent = visibles;
                }
            });
        });
    }

    document.addEventListener("DOMContentLoaded", function () {
        iniciarMenu();
        iniciarAvisos();
        iniciarConfirmaciones();
        iniciarEnvioUnico();
        iniciarPestanas();
        iniciarCopiado();
        iniciarFiltroTablero();
    });
})();
