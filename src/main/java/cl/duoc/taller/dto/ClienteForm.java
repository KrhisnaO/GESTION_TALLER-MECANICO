package cl.duoc.taller.dto;

import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.enums.TipoCliente;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public class ClienteForm {

    @NotNull(message = "Seleccione el tipo de cliente")
    private TipoCliente tipo = TipoCliente.PERSONA;

    @NotBlank(message = "Ingrese el RUT")
    private String rut;

    @NotBlank(message = "Ingrese el nombre o razón social")
    @Size(max = 120)
    private String nombre;

    @Size(max = 20)
    private String telefono;

    @Email(message = "Correo no válido")
    @Size(max = 120)
    private String email;

    public static ClienteForm desde(Cliente c) {
        ClienteForm f = new ClienteForm();
        f.tipo = c.getTipo();
        f.rut = c.getRut();
        f.nombre = c.getNombre();
        f.telefono = c.getTelefono();
        f.email = c.getEmail();
        return f;
    }

    public TipoCliente getTipo() { return tipo; }
    public void setTipo(TipoCliente tipo) { this.tipo = tipo; }
    public String getRut() { return rut; }
    public void setRut(String rut) { this.rut = rut; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
}
