package cl.duoc.taller.controller;

import cl.duoc.taller.dto.ServicioForm;
import cl.duoc.taller.enums.Modalidad;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.ServicioService;
import jakarta.validation.Valid;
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
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/servicios")
public class ServicioController {

    private final ServicioService service;

    public ServicioController(ServicioService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("servicios", service.listar(q));
        model.addAttribute("q", q);
        return "servicios/lista";
    }

    @GetMapping("/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String nuevo(Model model) {
        model.addAttribute("form", new ServicioForm());
        model.addAttribute("modalidades", Modalidad.values());
        return "servicios/form";
    }

    @PostMapping("/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(@Valid @ModelAttribute("form") ServicioForm form, BindingResult result,
                        Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.crear(form);
                flash.addFlashAttribute("exito", "Servicio creado");
                return "redirect:/servicios";
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("modalidades", Modalidad.values());
        return "servicios/form";
    }

    @GetMapping("/{id}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", ServicioForm.desde(service.obtener(id)));
        model.addAttribute("servicioId", id);
        model.addAttribute("modalidades", Modalidad.values());
        return "servicios/form";
    }

    @PostMapping("/{id}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ServicioForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.actualizar(id, form);
                flash.addFlashAttribute("exito", "Servicio actualizado");
                return "redirect:/servicios";
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("servicioId", id);
        model.addAttribute("modalidades", Modalidad.values());
        return "servicios/form";
    }

    @PostMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        service.cambiarEstado(id, activo);
        flash.addFlashAttribute("exito", activo ? "Servicio activado" : "Servicio desactivado");
        return "redirect:/servicios";
    }
}
