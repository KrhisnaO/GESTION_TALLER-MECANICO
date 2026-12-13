package cl.duoc.taller.controller;

import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.repository.UsuarioRepository;
import org.springframework.security.authentication.AnonymousAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
public class SesionVistaAdvice {

    private final UsuarioRepository usuarios;

    public SesionVistaAdvice(UsuarioRepository usuarios) {
        this.usuarios = usuarios;
    }

    @ModelAttribute("usuarioSesion")
    public Usuario usuarioSesion() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth instanceof AnonymousAuthenticationToken) {
            return null;
        }
        return usuarios.findByUsername(auth.getName()).orElse(null);
    }
}
