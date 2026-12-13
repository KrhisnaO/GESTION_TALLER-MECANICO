package cl.duoc.taller.controller;

import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.EnlaceService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/enlaces")
public class EnlaceController {

    private final EnlaceService service;

    public EnlaceController(EnlaceService service) {
        this.service = service;
    }

    @PostMapping("/orden/{ordenId}")
    public String emitir(@PathVariable Long ordenId, @RequestParam(required = false) Integer dias,
                         RedirectAttributes flash) {
        try {
            service.emitir(ordenId, dias);
            flash.addFlashAttribute("exito", "Enlace emitido. Recepción ya puede compartirlo con el cliente.");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + ordenId + "#cliente";
    }

    @PostMapping("/{enlaceId}/revocar")
    public String revocar(@PathVariable Long enlaceId, RedirectAttributes flash) {
        Long ordenId = service.revocar(enlaceId);
        flash.addFlashAttribute("exito", "Enlace revocado");
        return "redirect:/ordenes/" + ordenId + "#cliente";
    }
}
