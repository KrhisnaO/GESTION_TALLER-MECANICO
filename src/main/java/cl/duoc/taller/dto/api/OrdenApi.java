package cl.duoc.taller.dto.api;

import cl.duoc.taller.entity.Orden;
import java.time.LocalDateTime;

public record OrdenApi(
        Long id,
        String codigo,
        String estado,
        String patente,
        String vehiculo,
        String cliente,
        String mecanico,
        String motivo,
        Integer kilometraje,
        LocalDateTime fechaIngreso,
        LocalDateTime fechaEntrega) {

    public static OrdenApi desde(Orden orden) {
        return new OrdenApi(
                orden.getId(),
                orden.getCodigo(),
                orden.getEstado().getEtiqueta(),
                orden.getVehiculo().getPatente(),
                orden.getVehiculo().getDescripcion(),
                orden.getVehiculo().getCliente().getNombre(),
                orden.getMecanico() == null ? null : orden.getMecanico().getNombre(),
                orden.getMotivo(),
                orden.getKilometraje(),
                orden.getFechaIngreso(),
                orden.getFechaEntrega());
    }
}
