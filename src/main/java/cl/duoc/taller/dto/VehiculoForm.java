package cl.duoc.taller.dto;

import cl.duoc.taller.entity.Vehiculo;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public class VehiculoForm {

    @NotBlank(message = "Ingrese la patente")
    private String patente;

    @NotBlank(message = "Ingrese la marca")
    @Size(max = 40)
    private String marca;

    @NotBlank(message = "Ingrese el modelo")
    @Size(max = 60)
    private String modelo;

    @Min(value = 1950, message = "Año no válido")
    @Max(value = 2100, message = "Año no válido")
    private Integer anio;

    @Size(max = 30)
    private String color;

    public static VehiculoForm desde(Vehiculo v) {
        VehiculoForm f = new VehiculoForm();
        f.patente = v.getPatente();
        f.marca = v.getMarca();
        f.modelo = v.getModelo();
        f.anio = v.getAnio();
        f.color = v.getColor();
        return f;
    }

    public String getPatente() { return patente; }
    public void setPatente(String patente) { this.patente = patente; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public Integer getAnio() { return anio; }
    public void setAnio(Integer anio) { this.anio = anio; }
    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
