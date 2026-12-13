package cl.duoc.taller.ordenes;

import cl.duoc.taller.comun.RecursoNoEncontradoException;
import cl.duoc.taller.seguridad.Rol;
import cl.duoc.taller.seguridad.Usuario;
import cl.duoc.taller.seguridad.UsuarioActual;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
public class AccesoOrden {

    private final OrdenRepository ordenes;
    private final UsuarioActual usuarioActual;

    public AccesoOrden(OrdenRepository ordenes, UsuarioActual usuarioActual) {
        this.ordenes = ordenes;
        this.usuarioActual = usuarioActual;
    }

    public Orden paraLectura(Long ordenId) {
        Orden orden = buscar(ordenId);
        Usuario usuario = usuarioActual.obtener();
        if (usuario.tieneRol(Rol.MECANICO) && !orden.estaAsignadaA(usuario)) {
            throw new AccessDeniedException("La orden no está asignada a este usuario");
        }
        return orden;
    }

    public Orden paraTrabajoTecnico(Long ordenId) {
        Orden orden = buscar(ordenId);
        Usuario usuario = usuarioActual.obtener();
        boolean permitido = usuario.tieneRol(Rol.ADMIN) || orden.estaAsignadaA(usuario);
        if (!permitido) {
            throw new AccessDeniedException("Solo el mecánico asignado puede registrar trabajo técnico");
        }
        return orden;
    }

    public Orden paraGestion(Long ordenId) {
        Orden orden = buscar(ordenId);
        Usuario usuario = usuarioActual.obtener();
        if (usuario.tieneRol(Rol.MECANICO)) {
            throw new AccessDeniedException("Acción reservada a recepción y administración");
        }
        return orden;
    }

    private Orden buscar(Long ordenId) {
        return ordenes.findById(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));
    }
}
