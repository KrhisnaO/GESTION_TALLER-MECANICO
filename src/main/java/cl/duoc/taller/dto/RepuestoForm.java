package cl.duoc.taller.dto;

import cl.duoc.taller.entity.Repuesto;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class RepuestoForm {

    @NotBlank(message = "Ingrese el código")
    @Size(max = 30)
    private String codigo;

    @NotBlank(message = "Ingrese el nombre")
    @Size(max = 120)
    private String nombre;

    @NotNull(message = "Ingrese el stock mínimo")
    @Min(value = 0, message = "El stock mínimo no puede ser negativo")
    private Integer stockMinimo = 0;

    @NotNull(message = "Ingrese el precio de venta")
    @DecimalMin(value = "1", message = "El precio debe ser mayor a cero")
    @Digits(integer = 12, fraction = 0, message = "Ingrese un monto en pesos sin decimales")
    private BigDecimal precioVenta;

    public static RepuestoForm desde(Repuesto r) {
        RepuestoForm f = new RepuestoForm();
        f.codigo = r.getCodigo();
        f.nombre = r.getNombre();
        f.stockMinimo = r.getStockMinimo();
        f.precioVenta = r.getPrecioVenta();
        return f;
    }

    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public Integer getStockMinimo() { return stockMinimo; }
    public void setStockMinimo(Integer stockMinimo) { this.stockMinimo = stockMinimo; }
    public BigDecimal getPrecioVenta() { return precioVenta; }
    public void setPrecioVenta(BigDecimal precioVenta) { this.precioVenta = precioVenta; }
}
