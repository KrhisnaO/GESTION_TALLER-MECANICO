package cl.duoc.taller.controller;

import cl.duoc.taller.entity.ArchivoOrden;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.PortalService;
import org.springframework.http.CacheControl;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/seguimiento/{token}")
public class PortalController {

    private final PortalService service;

    public PortalController(PortalService service) {
        this.service = service;
    }

    @GetMapping
    public String ver(@PathVariable String token, Model model) {
        model.addAttribute("r", service.resumen(token));
        model.addAttribute("token", token);
        model.addAttribute("etapas", EstadoOrden.values());
        return "portal/seguimiento";
    }

    @PostMapping("/presupuestos/{presupuestoId}/decision")
    public String decidir(@PathVariable String token, @PathVariable Long presupuestoId,
                          @RequestParam boolean aprobado,
                          @RequestParam(defaultValue = "false") boolean confirmado,
                          RedirectAttributes flash) {
        try {
            service.decidir(token, presupuestoId, aprobado, confirmado);
            flash.addFlashAttribute("exito", aprobado ? "Presupuesto aprobado. Gracias." : "Presupuesto rechazado.");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/seguimiento/" + token;
    }

    @GetMapping("/archivos/{archivoId}")
    public ResponseEntity<byte[]> archivo(@PathVariable String token, @PathVariable Long archivoId) {
        ArchivoOrden archivo = service.archivo(token, archivoId);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(archivo.getTipoContenido()))
                .cacheControl(CacheControl.noStore())
                .body(service.contenidoArchivo(archivo));
    }

    @GetMapping("/presupuestos/{presupuestoId}/pdf")
    public ResponseEntity<byte[]> pdf(@PathVariable String token, @PathVariable Long presupuestoId) {
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .cacheControl(CacheControl.noStore())
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename("presupuesto-" + presupuestoId + ".pdf").build().toString())
                .body(service.pdfPresupuesto(token, presupuestoId));
    }
}
