package cl.duoc.taller.portal;

import cl.duoc.taller.comun.ReglaNegocioException;
import org.springframework.beans.factory.annotation.Value;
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
    private final String urlBase;

    public EnlaceController(EnlaceService service, @Value("${taller.url-base}") String urlBase) {
        this.service = service;
        this.urlBase = urlBase;
    }

    @PostMapping("/orden/{ordenId}")
    public String emitir(@PathVariable Long ordenId, @RequestParam(required = false) Integer dias,
                         RedirectAttributes flash) {
        try {
            String token = service.emitir(ordenId, dias);
            flash.addFlashAttribute("enlaceNuevo", urlBase + "/seguimiento/" + token);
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
