package cl.duoc.taller.service;

import cl.duoc.taller.dto.ServicioForm;
import cl.duoc.taller.entity.Servicio;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.ServicioRepository;
import cl.duoc.taller.util.Textos;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ServicioService {

    private final ServicioRepository repository;
    private final AuditoriaService auditoria;

    public ServicioService(ServicioRepository repository, AuditoriaService auditoria) {
        this.repository = repository;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<Servicio> listar(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return repository.findAllByOrderByNombre();
        }
        return repository.findByNombreContainingIgnoreCaseOrderByNombre(filtro.trim());
    }

    @Transactional(readOnly = true)
    public List<Servicio> activos() {
        return repository.findByActivoTrueOrderByNombre();
    }

    @Transactional(readOnly = true)
    public Servicio obtener(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Servicio no encontrado"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Servicio crear(ServicioForm form) {
        Servicio s = new Servicio();
        aplicar(s, form);
        repository.save(s);
        auditoria.registrar("CREAR_SERVICIO", "SERVICIO", s.getId(), s.getNombre() + " $" + s.getTarifa());
        return s;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Servicio actualizar(Long id, ServicioForm form) {
        Servicio s = obtener(id);
        aplicar(s, form);
        auditoria.registrar("EDITAR_SERVICIO", "SERVICIO", s.getId(), s.getNombre() + " $" + s.getTarifa());
        return s;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void cambiarEstado(Long id, boolean activo) {
        Servicio s = obtener(id);
        s.setActivo(activo);
        auditoria.registrar(activo ? "ACTIVAR_SERVICIO" : "DESACTIVAR_SERVICIO", "SERVICIO", s.getId(), s.getNombre());
    }

    private void aplicar(Servicio s, ServicioForm form) {
        String nombre = form.getNombre().trim();
        repository.findByNombreIgnoreCase(nombre)
                .filter(otro -> !otro.getId().equals(s.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un servicio con ese nombre");
                });
        s.setNombre(nombre);
        s.setDescripcion(Textos.limpiar(form.getDescripcion()));
        s.setModalidad(form.getModalidad());
        s.setTarifa(form.getTarifa());
    }
}
