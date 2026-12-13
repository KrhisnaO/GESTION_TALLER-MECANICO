package cl.duoc.taller.controller;

import cl.duoc.taller.dto.ClienteForm;
import cl.duoc.taller.dto.VehiculoForm;
import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.entity.Vehiculo;
import cl.duoc.taller.enums.TipoCliente;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.service.ClienteService;
import jakarta.validation.Valid;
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
public class ClienteController {

    private final ClienteService service;
    private final OrdenRepository ordenes;

    public ClienteController(ClienteService service, OrdenRepository ordenes) {
        this.service = service;
        this.ordenes = ordenes;
    }

    @GetMapping("/clientes")
    public String listar(@RequestParam(required = false) String q, Model model) {
        model.addAttribute("clientes", service.buscar(q));
        model.addAttribute("q", q);
        return "clientes/lista";
    }

    @GetMapping("/clientes/nuevo")
    public String nuevo(Model model) {
        model.addAttribute("form", new ClienteForm());
        model.addAttribute("tipos", TipoCliente.values());
        return "clientes/form";
    }

    @PostMapping("/clientes/nuevo")
    public String crear(@Valid @ModelAttribute("form") ClienteForm form, BindingResult result,
                        Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                Cliente c = service.crear(form);
                flash.addFlashAttribute("exito", "Cliente registrado");
                return "redirect:/clientes/" + c.getId();
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("tipos", TipoCliente.values());
        return "clientes/form";
    }

    @GetMapping("/clientes/{id}")
    public String ver(@PathVariable Long id, Model model) {
        model.addAttribute("cliente", service.obtener(id));
        return "clientes/detalle";
    }

    @GetMapping("/clientes/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        model.addAttribute("form", ClienteForm.desde(service.obtener(id)));
        model.addAttribute("clienteId", id);
        model.addAttribute("tipos", TipoCliente.values());
        return "clientes/form";
    }

    @PostMapping("/clientes/{id}/editar")
    public String actualizar(@PathVariable Long id, @Valid @ModelAttribute("form") ClienteForm form,
                             BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.actualizar(id, form);
                flash.addFlashAttribute("exito", "Cliente actualizado");
                return "redirect:/clientes/" + id;
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("clienteId", id);
        model.addAttribute("tipos", TipoCliente.values());
        return "clientes/form";
    }

    @PostMapping("/clientes/{id}/estado")
    public String estadoCliente(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        service.cambiarEstadoCliente(id, activo);
        flash.addFlashAttribute("exito", activo ? "Cliente activado" : "Cliente desactivado");
        return "redirect:/clientes/" + id;
    }

    @GetMapping("/clientes/{clienteId}/vehiculos/nuevo")
    public String nuevoVehiculo(@PathVariable Long clienteId, Model model) {
        model.addAttribute("form", new VehiculoForm());
        model.addAttribute("cliente", service.obtener(clienteId));
        return "clientes/vehiculo-form";
    }

    @PostMapping("/clientes/{clienteId}/vehiculos/nuevo")
    public String crearVehiculo(@PathVariable Long clienteId, @Valid @ModelAttribute("form") VehiculoForm form,
                                BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.crearVehiculo(clienteId, form);
                flash.addFlashAttribute("exito", "Vehículo registrado");
                return "redirect:/clientes/" + clienteId;
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("cliente", service.obtener(clienteId));
        return "clientes/vehiculo-form";
    }

    @GetMapping("/vehiculos/{id}")
    public String verVehiculo(@PathVariable Long id, Model model) {
        model.addAttribute("vehiculo", service.obtenerVehiculo(id));
        model.addAttribute("ordenes", ordenes.findByVehiculoIdOrderByFechaIngresoDesc(id));
        return "clientes/vehiculo-detalle";
    }

    @GetMapping("/vehiculos/{id}/editar")
    public String editarVehiculo(@PathVariable Long id, Model model) {
        Vehiculo v = service.obtenerVehiculo(id);
        model.addAttribute("form", VehiculoForm.desde(v));
        model.addAttribute("cliente", v.getCliente());
        model.addAttribute("vehiculoId", id);
        return "clientes/vehiculo-form";
    }

    @PostMapping("/vehiculos/{id}/editar")
    public String actualizarVehiculo(@PathVariable Long id, @Valid @ModelAttribute("form") VehiculoForm form,
                                     BindingResult result, Model model, RedirectAttributes flash) {
        if (!result.hasErrors()) {
            try {
                service.actualizarVehiculo(id, form);
                flash.addFlashAttribute("exito", "Vehículo actualizado");
                return "redirect:/vehiculos/" + id;
            } catch (ReglaNegocioException e) {
                model.addAttribute("error", e.getMessage());
            }
        }
        model.addAttribute("cliente", service.obtenerVehiculo(id).getCliente());
        model.addAttribute("vehiculoId", id);
        return "clientes/vehiculo-form";
    }

    @PostMapping("/vehiculos/{id}/estado")
    public String estadoVehiculo(@PathVariable Long id, @RequestParam boolean activo, RedirectAttributes flash) {
        service.cambiarEstadoVehiculo(id, activo);
        flash.addFlashAttribute("exito", activo ? "Vehículo activado" : "Vehículo desactivado");
        return "redirect:/vehiculos/" + id;
    }
}
