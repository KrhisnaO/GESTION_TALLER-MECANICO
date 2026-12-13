package cl.duoc.taller.controller;

import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.InventarioService;
import cl.duoc.taller.service.PresupuestoPdf;
import cl.duoc.taller.service.PresupuestoService;
import cl.duoc.taller.service.ServicioService;
import java.math.BigDecimal;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PresupuestoController {

    private final PresupuestoService service;
    private final PresupuestoPdf pdf;
    private final ServicioService servicioService;
    private final InventarioService inventarioService;

    public PresupuestoController(PresupuestoService service, PresupuestoPdf pdf, ServicioService servicioService,
                                 InventarioService inventarioService) {
        this.service = service;
        this.pdf = pdf;
        this.servicioService = servicioService;
        this.inventarioService = inventarioService;
    }

    @PostMapping("/ordenes/{ordenId}/diagnosticos")
    public String diagnostico(@PathVariable Long ordenId, @RequestParam(required = false) String descripcion,
                              RedirectAttributes flash) {
        try {
            service.registrarDiagnostico(ordenId, descripcion);
            flash.addFlashAttribute("exito", "Diagnóstico registrado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + ordenId + "#diagnostico";
    }

    @PostMapping("/ordenes/{ordenId}/presupuestos")
    public String crearVersion(@PathVariable Long ordenId, RedirectAttributes flash) {
        try {
            Presupuesto p = service.crearVersion(ordenId);
            return "redirect:/presupuestos/" + p.getId();
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/ordenes/" + ordenId + "#presupuestos";
        }
    }

    @GetMapping("/presupuestos/{id}")
    public String ver(@PathVariable Long id, Model model) {
        Presupuesto p = service.obtener(id);
        model.addAttribute("p", p);
        if (p.isEditable()) {
            model.addAttribute("servicios", servicioService.activos());
            model.addAttribute("repuestos", inventarioService.activos());
        }
        return "presupuestos/detalle";
    }

    @PostMapping("/presupuestos/{id}/servicios")
    public String agregarServicio(@PathVariable Long id, @RequestParam Long servicioId,
                                  @RequestParam(required = false) BigDecimal cantidad, RedirectAttributes flash) {
        try {
            service.agregarServicio(id, servicioId, cantidad);
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/presupuestos/" + id;
    }

    @PostMapping("/presupuestos/{id}/repuestos")
    public String agregarRepuesto(@PathVariable Long id, @RequestParam Long repuestoId,
                                  @RequestParam(required = false) BigDecimal cantidad, RedirectAttributes flash) {
        try {
            service.agregarRepuesto(id, repuestoId, cantidad);
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/presupuestos/" + id;
    }

    @PostMapping("/presupuestos/{id}/detalles/{detalleId}/quitar")
    public String quitar(@PathVariable Long id, @PathVariable Long detalleId, RedirectAttributes flash) {
        try {
            service.quitarDetalle(id, detalleId);
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/presupuestos/" + id;
    }

    @PostMapping("/presupuestos/{id}/descartar")
    public String descartar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            Long ordenId = service.descartarBorrador(id);
            flash.addFlashAttribute("exito", "Borrador descartado");
            return "redirect:/ordenes/" + ordenId + "#presupuestos";
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
            return "redirect:/presupuestos/" + id;
        }
    }

    @PostMapping("/presupuestos/{id}/autorizar")
    public String autorizar(@PathVariable Long id, RedirectAttributes flash) {
        try {
            service.autorizar(id);
            flash.addFlashAttribute("exito", "Presupuesto autorizado. Ya es visible para el cliente mediante su enlace.");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/presupuestos/" + id;
    }

    @GetMapping("/presupuestos/{id}/pdf")
    public ResponseEntity<byte[]> descargarPdf(@PathVariable Long id) {
        Presupuesto p = service.obtener(id);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(p.getOrden().getCodigo() + "-v" + p.getNumeroVersion() + ".pdf").build().toString())
                .body(pdf.generar(p));
    }
}
