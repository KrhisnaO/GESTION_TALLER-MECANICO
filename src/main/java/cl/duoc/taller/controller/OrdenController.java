package cl.duoc.taller.controller;

import cl.duoc.taller.dto.OrdenForm;
import cl.duoc.taller.entity.ArchivoOrden;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.enums.Combustible;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.enums.MetodoPago;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.security.UsuarioActual;
import cl.duoc.taller.service.AlmacenArchivos;
import cl.duoc.taller.service.ClienteService;
import cl.duoc.taller.service.EnlaceService;
import cl.duoc.taller.service.InventarioService;
import cl.duoc.taller.service.OrdenService;
import cl.duoc.taller.service.PagoService;
import cl.duoc.taller.service.PresupuestoService;
import cl.duoc.taller.service.PublicacionService;
import cl.duoc.taller.service.SaldoService;
import cl.duoc.taller.service.UsuarioService;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/ordenes")
public class OrdenController {

    private final OrdenService service;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final UsuarioActual usuarioActual;
    private final PresupuestoService presupuestoService;
    private final InventarioService inventarioService;
    private final PagoService pagoService;
    private final SaldoService saldoService;
    private final EnlaceService enlaceService;
    private final PublicacionService publicacionService;
    private final AlmacenArchivos almacen;

    public OrdenController(OrdenService service, ClienteService clienteService, UsuarioService usuarioService,
                           UsuarioActual usuarioActual, PresupuestoService presupuestoService,
                           InventarioService inventarioService, PagoService pagoService, SaldoService saldoService,
                           EnlaceService enlaceService, PublicacionService publicacionService, AlmacenArchivos almacen) {
        this.service = service;
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
        this.usuarioActual = usuarioActual;
        this.presupuestoService = presupuestoService;
        this.inventarioService = inventarioService;
        this.pagoService = pagoService;
        this.saldoService = saldoService;
        this.enlaceService = enlaceService;
        this.publicacionService = publicacionService;
        this.almacen = almacen;
    }

    @GetMapping
    public String tablero(Model model) {
        model.addAttribute("columnas", service.tablero());
        model.addAttribute("entregadas", service.entregadasRecientes());
        return "ordenes/tablero";
    }

    @GetMapping("/nueva")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public String nueva(@RequestParam(required = false) Long vehiculoId, Model model) {
        OrdenForm form = new OrdenForm();
        form.setVehiculoId(vehiculoId);
        model.addAttribute("form", form);
        cargarFormulario(model);
        return "ordenes/form";
    }

    @PostMapping("/nueva")
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public String crear(@Valid @ModelAttribute("form") OrdenForm form, BindingResult result,
                        Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Orden orden = service.crear(form);
                flash.addFlashAttribute("exito", "Orden " + orden.getCodigo() + " registrada");
                return "redirect:/ordenes/" + orden.getId();
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        cargarFormulario(model);
        return "ordenes/form";
    }

    @GetMapping("/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Orden orden = service.obtener(id);
        Usuario usuario = usuarioActual.obtener();
        boolean gestion = !usuario.tieneRol(Rol.MECANICO);

        model.addAttribute("orden", orden);
        model.addAttribute("etapas", EstadoOrden.values());
        model.addAttribute("siguientes", service.siguientesEstados(orden));
        model.addAttribute("historial", service.historialEstados(id));
        model.addAttribute("notas", service.notas(id));
        model.addAttribute("archivos", service.archivos(id));
        model.addAttribute("diagnosticos", presupuestoService.diagnosticos(id));
        model.addAttribute("presupuestos", presupuestoService.versiones(id));
        model.addAttribute("vigente", saldoService.presupuestoVigente(id).orElse(null));
        model.addAttribute("consumos", inventarioService.consumosOrden(id));
        model.addAttribute("puedeTrabajoTecnico", usuario.tieneRol(Rol.ADMIN) || orden.estaAsignadaA(usuario));
        model.addAttribute("gestion", gestion);
        if (gestion) {
            model.addAttribute("mecanicos", usuarioService.mecanicosActivos());
            model.addAttribute("repuestos", inventarioService.activos());
            model.addAttribute("pagos", pagoService.pagosDeOrden(id));
            model.addAttribute("metodos", MetodoPago.values());
            model.addAttribute("totalAprobado", saldoService.totalAprobado(id));
            model.addAttribute("totalPagado", saldoService.totalPagado(id));
            model.addAttribute("saldo", saldoService.saldo(id));
            model.addAttribute("enlaceVigente", enlaceService.enlaceVigente(id).orElse(null));
        }
        if (usuario.tieneRol(Rol.ADMIN)) {
            model.addAttribute("enlaces", enlaceService.enlacesDeOrden(id));
        }
        return "ordenes/detalle";
    }

    @PostMapping("/{id}/asignar")
    public String asignar(@PathVariable Long id, @RequestParam Long mecanicoId, RedirectAttributes flash) {
        try {
            service.asignar(id, mecanicoId);
            flash.addFlashAttribute("exito", "Mecánico asignado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + id;
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam EstadoOrden estado,
                                @RequestParam(required = false) String observacion, RedirectAttributes flash) {
        try {
            service.cambiarEstado(id, estado, observacion);
            flash.addFlashAttribute("exito", "Estado actualizado a " + estado.getEtiqueta());
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + id;
    }

    @PostMapping("/{id}/control")
    public String control(@PathVariable Long id, @RequestParam boolean aprobado,
                          @RequestParam(required = false) String observacion, RedirectAttributes flash) {
        try {
            service.registrarControl(id, aprobado, observacion);
            flash.addFlashAttribute("exito", "Control de calidad registrado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + id;
    }

    @PostMapping("/{id}/notas")
    public String agregarNota(@PathVariable Long id, @RequestParam(required = false) String texto,
                              RedirectAttributes flash) {
        try {
            service.agregarNota(id, texto);
            flash.addFlashAttribute("exito", "Nota guardada. No es visible para el cliente hasta publicarla.");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + id + "#avances";
    }

    @PostMapping("/{id}/archivos")
    public String subirArchivo(@PathVariable Long id, @RequestParam("archivo") MultipartFile archivo,
                               RedirectAttributes flash) {
        try {
            service.subirArchivo(id, archivo);
            flash.addFlashAttribute("exito", "Foto guardada. No es visible para el cliente hasta publicarla.");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + id + "#avances";
    }

    @GetMapping("/{id}/archivos/{archivoId}")
    public ResponseEntity<byte[]> verArchivo(@PathVariable Long id, @PathVariable Long archivoId) {
        ArchivoOrden archivo = service.obtenerArchivo(id, archivoId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.getTipoContenido()))
                .cacheControl(CacheControl.noStore())
                .body(almacen.leer(archivo.getNombreAlmacenado()));
    }

    @PostMapping("/{id}/notas/{notaId}/publicacion")
    public String publicarNota(@PathVariable Long id, @PathVariable Long notaId, @RequestParam boolean publicar,
                               RedirectAttributes flash) {
        Long ordenId = publicacionService.publicarNota(notaId, publicar);
        flash.addFlashAttribute("exito", publicar ? "Nota publicada para el cliente" : "Nota retirada del portal");
        return "redirect:/ordenes/" + ordenId + "#avances";
    }

    @PostMapping("/{id}/archivos/{archivoId}/publicacion")
    public String publicarArchivo(@PathVariable Long id, @PathVariable Long archivoId, @RequestParam boolean publicar,
                                  RedirectAttributes flash) {
        Long ordenId = publicacionService.publicarArchivo(archivoId, publicar);
        flash.addFlashAttribute("exito", publicar ? "Foto publicada para el cliente" : "Foto retirada del portal");
        return "redirect:/ordenes/" + ordenId + "#avances";
    }

    private void cargarFormulario(Model model) {
        model.addAttribute("vehiculos", clienteService.vehiculosActivos());
        model.addAttribute("mecanicos", usuarioService.mecanicosActivos());
        model.addAttribute("combustibles", Combustible.values());
    }
}
