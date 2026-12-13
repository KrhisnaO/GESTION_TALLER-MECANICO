package cl.duoc.taller.dto;

import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.enums.Rol;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class UsuarioForm {

    @NotBlank(message = "Ingrese el nombre de usuario")
    @Pattern(regexp = "[a-zA-Z0-9._-]{3,40}", message = "Use entre 3 y 40 letras, números, punto o guion")
    private String username;

    @NotBlank(message = "Ingrese el nombre")
    @Size(max = 100)
    private String nombre;

    @Size(max = 72, message = "La contraseña no puede superar 72 caracteres")
    private String password;

    @NotNull(message = "Seleccione un rol")
    private Rol rol;

    public static UsuarioForm desde(Usuario u) {
        UsuarioForm f = new UsuarioForm();
        f.username = u.getUsername();
        f.nombre = u.getNombre();
        f.rol = u.getRol();
        return f;
    }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }
    public Rol getRol() { return rol; }
    public void setRol(Rol rol) { this.rol = rol; }
}
