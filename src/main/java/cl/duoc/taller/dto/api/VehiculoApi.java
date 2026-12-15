package cl.duoc.taller.dto.api;

import cl.duoc.taller.entity.Vehiculo;

public record VehiculoApi(Long id, String patente, String marca, String modelo, Integer anio, boolean activo) {

    public static VehiculoApi desde(Vehiculo vehiculo) {
        return new VehiculoApi(vehiculo.getId(), vehiculo.getPatente(), vehiculo.getMarca(),
                vehiculo.getModelo(), vehiculo.getAnio(), vehiculo.isActivo());
    }
}
