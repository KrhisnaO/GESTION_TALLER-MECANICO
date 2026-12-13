package cl.duoc.taller.controller;

import cl.duoc.taller.dto.UsuarioForm;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.UsuarioService;
import jakarta.validation.Valid;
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
@RequestMapping("/usuarios")
public class UsuarioController {

    private final UsuarioService service;

    public UsuarioController(UsuarioService service) {
        this.service = service;
    }

    @GetMapping
    public String listar(Model model) {
        model.addAttribute("usuarios", service.listar());
        return "usuarios/lista";
    }

    @GetMapping("/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new UsuarioForm());
        model.addAttribute("roles", Rol.values());
        return "usuarios/form";
    }

    @PostMapping("/nuevo")
    public String crear(@Valid @ModelAttribute("form") UsuarioForm form, BindingResult result,
                        Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.crear(form);
                flash.addFlashAttribute("exito", "Usuario creado");
                return "redirect:/usuarios";
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("roles", Rol.values());
        return "usuarios/form";
    }

    @GetMapping("/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", UsuarioForm.desde(service.obtener(id)));
        model.addAttribute("usuarioId", id);
        model.addAttribute("roles", Rol.values());
        return "usuarios/form";
    }

    @PostMapping("/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") UsuarioForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.actualizar(id, form);
                flash.addFlashAttribute("exito", "Usuario actualizado");
                return "redirect:/usuarios";
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("usuarioId", id);
        model.addAttribute("roles", Rol.values());
        return "usuarios/form";
    }

    @PostMapping("/{id}/estado")
    public String cambiarEstado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        try {
            service.cambiarEstado(id, activo);
            flash.addFlashAttribute("exito", activo ? "Usuario activado" : "Usuario desactivado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/usuarios";
    }
}
