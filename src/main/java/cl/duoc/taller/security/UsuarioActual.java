package cl.duoc.taller.security;

import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.repository.UsuarioRepository;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class UsuarioActual {

    private final UsuarioRepository repository;

    public UsuarioActual(UsuarioRepository repository) {
        this.repository = repository;
    }

    public Usuario obtener() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated()) {
            throw new AccessDeniedException("Sesión requerida");
        }
        return repository.findByUsername(auth.getName())
                .filter(Usuario::isActivo)
                .orElseThrow(() -> new AccessDeniedException("Usuario no habilitado"));
    }
}
