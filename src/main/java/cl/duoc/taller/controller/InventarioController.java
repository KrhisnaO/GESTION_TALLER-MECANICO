package cl.duoc.taller.controller;

import cl.duoc.taller.dto.RepuestoForm;
import cl.duoc.taller.entity.Repuesto;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.InventarioService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class InventarioController {

    private final InventarioService service;

    public InventarioController(InventarioService service) {
        this.service = service;
    }

    @GetMapping("/inventario")
    public String listar(Model model) {
        model.addAttribute("repuestos", service.listar());
        return "inventario/lista";
    }

    @GetMapping("/inventario/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("repuesto", service.obtener(id));
        model.addAttribute("movimientos", service.movimientos(id));
        return "inventario/detalle";
    }

    @GetMapping("/inventario/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String nuevo(Model model) {
        model.addAttribute("form", new RepuestoForm());
        return "inventario/form";
    }

    @PostMapping("/inventario/nuevo")
    @PreAuthorize("hasRole('ADMIN')")
    public String crear(@Valid @ModelAttribute("form") RepuestoForm form, BindingResult result,
                        Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Repuesto r = service.crear(form);
                flash.addFlashAttribute("exito", "Repuesto creado. Registre una entrada para cargar stock.");
                return "redirect:/inventario/" + r.getId();
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        return "inventario/form";
    }

    @GetMapping("/inventario/{id}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", RepuestoForm.desde(service.obtener(id)));
        model.addAttribute("repuestoId", id);
        return "inventario/form";
    }

    @PostMapping("/inventario/{id}/editar")
    @PreAuthorize("hasRole('ADMIN')")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") RepuestoForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.actualizar(id, form);
                flash.addFlashAttribute("exito", "Repuesto actualizado");
                return "redirect:/inventario/" + id;
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("repuestoId", id);
        return "inventario/form";
    }

    @PostMapping("/inventario/{id}/estado")
    public String estado(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        service.cambiarEstado(id, activo);
        flash.addFlashAttribute("exito", activo ? "Repuesto activado" : "Repuesto desactivado");
        return "redirect:/inventario/" + id;
    }

    @PostMapping("/inventario/{id}/entradas")
    public String entrada(@PathVariable Long id, @RequestParam(required = false) Integer cantidad,
                          @RequestParam(required = false) String motivo, RedirectAttributes flash) {
        try {
            service.registrarEntrada(id, cantidad == null ? 0 : cantidad, motivo);
            flash.addFlashAttribute("exito", "Entrada registrada");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventario/" + id;
    }

    @PostMapping("/inventario/{id}/ajustes")
    public String ajuste(@PathVariable Long id, @RequestParam(required = false) Integer diferencia,
                         @RequestParam(required = false) String motivo, RedirectAttributes flash) {
        try {
            service.ajustar(id, diferencia == null ? 0 : diferencia, motivo);
            flash.addFlashAttribute("exito", "Ajuste registrado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/inventario/" + id;
    }

    @PostMapping("/ordenes/{ordenId}/consumos")
    public String consumo(@PathVariable Long ordenId, @RequestParam Long repuestoId,
                          @RequestParam(required = false) Integer cantidad,
                          @RequestParam(required = false) String motivo, RedirectAttributes flash) {
        try {
            service.registrarConsumo(repuestoId, ordenId, cantidad == null ? 0 : cantidad, motivo);
            flash.addFlashAttribute("exito", "Consumo registrado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + ordenId + "#repuestos";
    }

    @PostMapping("/inventario/movimientos/{movimientoId}/revertir")
    public String revertir(@PathVariable Long movimientoId, @RequestParam(required = false) String motivo,
                           @RequestParam String volverA, RedirectAttributes flash) {
        try {
            service.revertirConsumo(movimientoId, motivo);
            flash.addFlashAttribute("exito", "Consumo revertido");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:" + (volverA.startsWith("/") && !volverA.startsWith("//") ? volverA : "/inventario");
    }
}
