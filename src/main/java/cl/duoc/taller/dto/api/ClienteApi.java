package cl.duoc.taller.dto.api;

import cl.duoc.taller.entity.Cliente;
import java.util.List;

public record ClienteApi(
        Long id,
        String tipo,
        String rut,
        String nombre,
        String telefono,
        String email,
        boolean activo,
        List<VehiculoApi> vehiculos) {

    public static ClienteApi desde(Cliente cliente) {
        return new ClienteApi(
                cliente.getId(),
                cliente.getTipo().getEtiqueta(),
                cliente.getRut(),
                cliente.getNombre(),
                cliente.getTelefono(),
                cliente.getEmail(),
                cliente.isActivo(),
                cliente.getVehiculos().stream().map(VehiculoApi::desde).toList());
    }
}
