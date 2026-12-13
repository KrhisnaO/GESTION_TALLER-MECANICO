package cl.duoc.taller.service;

import cl.duoc.taller.entity.Auditoria;
import cl.duoc.taller.repository.AuditoriaRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuditoriaService {

    public static final String AUTOR_CLIENTE = "cliente (enlace)";

    private final AuditoriaRepository repository;

    public AuditoriaService(AuditoriaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public void registrar(String accion, String entidad, Long entidadId, String detalle) {
        repository.save(new Auditoria(accion, entidad, entidadId, autorActual(), detalle));
    }

    @Transactional
    public void registrarCliente(String accion, String entidad, Long entidadId, String detalle) {
        repository.save(new Auditoria(accion, entidad, entidadId, AUTOR_CLIENTE, detalle));
    }

    private String autorActual() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || "anonymousUser".equals(auth.getName())) {
            return "sistema";
        }
        return auth.getName();
    }
}
