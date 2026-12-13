package cl.duoc.taller.dto;

import cl.duoc.taller.enums.Combustible;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class OrdenForm {

    @NotNull(message = "Seleccione el vehículo")
    private Long vehiculoId;

    @NotBlank(message = "Ingrese el motivo de ingreso")
    @Size(max = 500)
    private String motivo;

    @NotNull(message = "Ingrese el kilometraje")
    @Min(value = 0, message = "El kilometraje no puede ser negativo")
    private Integer kilometraje;

    @NotNull(message = "Seleccione el nivel de combustible")
    private Combustible combustible;

    @Size(max = 500)
    private String pertenencias;

    private Long mecanicoId;

    public Long getVehiculoId() { return vehiculoId; }
    public void setVehiculoId(Long vehiculoId) { this.vehiculoId = vehiculoId; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Integer getKilometraje() { return kilometraje; }
    public void setKilometraje(Integer kilometraje) { this.kilometraje = kilometraje; }
    public Combustible getCombustible() { return combustible; }
    public void setCombustible(Combustible combustible) { this.combustible = combustible; }
    public String getPertenencias() { return pertenencias; }
    public void setPertenencias(String pertenencias) { this.pertenencias = pertenencias; }
    public Long getMecanicoId() { return mecanicoId; }
    public void setMecanicoId(Long mecanicoId) { this.mecanicoId = mecanicoId; }
}
