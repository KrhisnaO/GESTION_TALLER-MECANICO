package cl.duoc.taller.service;

import cl.duoc.taller.dto.UsuarioForm;
import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.PerfilRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import cl.duoc.taller.security.UsuarioActual;
import java.util.List;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class UsuarioService {

    private static final int LARGO_MINIMO_CLAVE = 8;

    private final UsuarioRepository repository;
    private final PerfilRepository perfiles;
    private final PasswordEncoder passwordEncoder;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public UsuarioService(UsuarioRepository repository, PerfilRepository perfiles, PasswordEncoder passwordEncoder,
                          UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.repository = repository;
        this.perfiles = perfiles;
        this.passwordEncoder = passwordEncoder;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<Usuario> listar() {
        return repository.findAllByOrderByNombre();
    }

    @Transactional(readOnly = true)
    public Usuario obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Usuario no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Usuario> mecanicosActivos() {
        return repository.findByPerfilCodigoAndActivoTrueOrderByNombre(Rol.MECANICO);
    }

    public Usuario crear(UsuarioForm form) {
        String username = form.getUsername().trim().toLowerCase();
        if (repository.existsByUsername(username)) {
            throw new ReglaNegocioException("El nombre de usuario ya existe");
        }
        validarClave(form.getPassword());
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre(form.getNombre().trim());
        u.setPerfil(perfiles.obtener(form.getRol()));
        u.setPassword(passwordEncoder.encode(form.getPassword()));
        repository.save(u);
        auditoria.registrar("CREAR_USUARIO", "USUARIO", u.getId(), u.getUsername() + " / " + u.getRol());
        return u;
    }

    public Usuario actualizar(Long id, UsuarioForm form) {
        Usuario u = obtener(id);
        if (esUsuarioActual(u) && form.getRol() != u.getRol()) {
            throw new ReglaNegocioException("No puede cambiar su propio rol");
        }
        u.setNombre(form.getNombre().trim());
        u.setPerfil(perfiles.obtener(form.getRol()));
        if (form.getPassword() != null && !form.getPassword().isBlank()) {
            validarClave(form.getPassword());
            u.setPassword(passwordEncoder.encode(form.getPassword()));
        }
        auditoria.registrar("EDITAR_USUARIO", "USUARIO", u.getId(), u.getUsername() + " / " + u.getRol());
        return u;
    }

    public void cambiarEstado(Long id, boolean activo) {
        Usuario u = obtener(id);
        if (esUsuarioActual(u) && !activo) {
            throw new ReglaNegocioException("No puede desactivar su propia cuenta");
        }
        u.setActivo(activo);
        auditoria.registrar(activo ? "ACTIVAR_USUARIO" : "DESACTIVAR_USUARIO", "USUARIO", u.getId(), u.getUsername());
    }

    private boolean esUsuarioActual(Usuario u) {
        return usuarioActual.obtener().getId().equals(u.getId());
    }

    private void validarClave(String clave) {
        if (clave == null || clave.length() < LARGO_MINIMO_CLAVE) {
            throw new ReglaNegocioException("La contraseña debe tener al menos " + LARGO_MINIMO_CLAVE + " caracteres");
        }
    }
}
