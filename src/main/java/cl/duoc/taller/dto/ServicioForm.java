package cl.duoc.taller.dto;

import cl.duoc.taller.entity.Servicio;
import cl.duoc.taller.enums.Modalidad;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class ServicioForm {

    @NotBlank(message = "Ingrese el nombre")
    @Size(max = 100)
    private String nombre;

    @Size(max = 300)
    private String descripcion;

    @NotNull(message = "Seleccione la modalidad")
    private Modalidad modalidad = Modalidad.FIJO;

    @NotNull(message = "Ingrese la tarifa")
    @DecimalMin(value = "1", message = "La tarifa debe ser mayor a cero")
    @Digits(integer = 12, fraction = 0, message = "Ingrese un monto en pesos sin decimales")
    private BigDecimal tarifa;

    public static ServicioForm desde(Servicio s) {
        ServicioForm f = new ServicioForm();
        f.nombre = s.getNombre();
        f.descripcion = s.getDescripcion();
        f.modalidad = s.getModalidad();
        f.tarifa = s.getTarifa();
        return f;
    }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getDescripcion() { return descripcion; }
    public void setDescripcion(String descripcion) { this.descripcion = descripcion; }
    public Modalidad getModalidad() { return modalidad; }
    public void setModalidad(Modalidad modalidad) { this.modalidad = modalidad; }
    public BigDecimal getTarifa() { return tarifa; }
    public void setTarifa(BigDecimal tarifa) { this.tarifa = tarifa; }
}
