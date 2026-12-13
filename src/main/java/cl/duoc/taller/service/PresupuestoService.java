package cl.duoc.taller.service;

import cl.duoc.taller.entity.DetallePresupuesto;
import cl.duoc.taller.entity.Diagnostico;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.entity.Repuesto;
import cl.duoc.taller.entity.Servicio;
import cl.duoc.taller.enums.EstadoPresupuesto;
import cl.duoc.taller.enums.TipoDetalle;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.DiagnosticoRepository;
import cl.duoc.taller.repository.PresupuestoRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.security.AccesoOrden;
import cl.duoc.taller.security.UsuarioActual;
import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PresupuestoService {

    private final PresupuestoRepository presupuestos;
    private final DiagnosticoRepository diagnosticos;
    private final ServicioService servicioService;
    private final RepuestoRepository repuestos;
    private final AccesoOrden acceso;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;
    private final BigDecimal tasaImpuesto;

    public PresupuestoService(PresupuestoRepository presupuestos, DiagnosticoRepository diagnosticos,
                              ServicioService servicioService, RepuestoRepository repuestos, AccesoOrden acceso,
                              UsuarioActual usuarioActual, AuditoriaService auditoria,
                              @Value("${taller.impuesto}") BigDecimal tasaImpuesto) {
        this.presupuestos = presupuestos;
        this.diagnosticos = diagnosticos;
        this.servicioService = servicioService;
        this.repuestos = repuestos;
        this.acceso = acceso;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
        this.tasaImpuesto = tasaImpuesto;
    }

    public Diagnostico registrarDiagnostico(Long ordenId, String descripcion) {
        Orden orden = acceso.paraTrabajoTecnico(ordenId);
        if (!orden.isAbierta()) {
            throw new ReglaNegocioException("La orden ya fue entregada");
        }
        if (descripcion == null || descripcion.isBlank()) {
            throw new ReglaNegocioException("Escriba el diagnóstico");
        }
        if (descripcion.length() > 2000) {
            throw new ReglaNegocioException("El diagnóstico no puede superar 2000 caracteres");
        }
        return diagnosticos.save(new Diagnostico(orden, descripcion.trim(), usuarioActual.obtener().getUsername()));
    }

    @Transactional(readOnly = true)
    public List<Diagnostico> diagnosticos(Long ordenId) {
        acceso.paraLectura(ordenId);
        return diagnosticos.findByOrdenIdOrderByFechaAsc(ordenId);
    }

    @Transactional(readOnly = true)
    public List<Presupuesto> versiones(Long ordenId) {
        acceso.paraLectura(ordenId);
        return presupuestos.findByOrdenIdOrderByNumeroVersionDesc(ordenId);
    }

    @Transactional(readOnly = true)
    public Presupuesto obtener(Long presupuestoId) {
        Presupuesto p = buscar(presupuestoId);
        acceso.paraLectura(p.getOrden().getId());
        return p;
    }

    public Presupuesto crearVersion(Long ordenId) {
        Orden orden = acceso.paraGestion(ordenId);
        if (!orden.isAbierta()) {
            throw new ReglaNegocioException("La orden ya fue entregada");
        }
        if (presupuestos.existsByOrdenIdAndEstado(ordenId, EstadoPresupuesto.BORRADOR)) {
            throw new ReglaNegocioException("Ya existe una versión en borrador para esta orden");
        }
        Optional<Presupuesto> base = presupuestos
                .findFirstByOrdenIdAndEstadoOrderByNumeroVersionDesc(ordenId, EstadoPresupuesto.APROBADO)
                .or(() -> presupuestos.findFirstByOrdenIdOrderByNumeroVersionDesc(ordenId));
        int version = presupuestos.maximaVersion(ordenId) + 1;
        Presupuesto nuevo = new Presupuesto(orden, version, tasaImpuesto, usuarioActual.obtener().getUsername());
        base.ifPresent(anterior -> anterior.getDetalles().forEach(d -> nuevo.agregarDetalle(d.copiar())));
        presupuestos.save(nuevo);
        auditoria.registrar("CREAR_PRESUPUESTO", "PRESUPUESTO", nuevo.getId(), orden.getCodigo() + " v" + version);
        return nuevo;
    }

    public void agregarServicio(Long presupuestoId, Long servicioId, BigDecimal cantidad) {
        Presupuesto p = editable(presupuestoId);
        Servicio servicio = servicioService.obtener(servicioId);
        if (!servicio.isActivo()) {
            throw new ReglaNegocioException("El servicio está desactivado");
        }
        validarCantidad(cantidad);
        p.agregarDetalle(new DetallePresupuesto(TipoDetalle.SERVICIO, servicio, null, servicio.getNombre(),
                cantidad, servicio.getTarifa()));
    }

    public void agregarRepuesto(Long presupuestoId, Long repuestoId, BigDecimal cantidad) {
        Presupuesto p = editable(presupuestoId);
        Repuesto repuesto = repuestos.findById(repuestoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Repuesto no encontrado"));
        if (!repuesto.isActivo()) {
            throw new ReglaNegocioException("El repuesto está desactivado");
        }
        validarCantidad(cantidad);
        if (cantidad.stripTrailingZeros().scale() > 0) {
            throw new ReglaNegocioException("La cantidad de repuestos debe ser un número entero");
        }
        p.agregarDetalle(new DetallePresupuesto(TipoDetalle.REPUESTO, null, repuesto, repuesto.getNombre(),
                cantidad, repuesto.getPrecioVenta()));
    }

    public void quitarDetalle(Long presupuestoId, Long detalleId) {
        editable(presupuestoId).quitarDetalle(detalleId);
    }

    public Long descartarBorrador(Long presupuestoId) {
        Presupuesto p = editable(presupuestoId);
        Long ordenId = p.getOrden().getId();
        presupuestos.delete(p);
        return ordenId;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void autorizar(Long presupuestoId) {
        Presupuesto p = buscar(presupuestoId);
        if (!p.isEditable()) {
            throw new ReglaNegocioException("Solo se autoriza una versión en borrador");
        }
        if (p.getDetalles().isEmpty()) {
            throw new ReglaNegocioException("El presupuesto no tiene líneas");
        }
        presupuestos.findByOrdenIdAndEstado(p.getOrden().getId(), EstadoPresupuesto.AUTORIZADO)
                .forEach(Presupuesto::reemplazar);
        p.autorizar(usuarioActual.obtener().getUsername());
        auditoria.registrar("AUTORIZAR_PRESUPUESTO", "PRESUPUESTO", p.getId(),
                p.getOrden().getCodigo() + " v" + p.getNumeroVersion() + " total " + p.getTotal().toPlainString());
    }

    public void registrarDecisionCliente(Long ordenId, Long presupuestoId, boolean aprobado) {
        Presupuesto p = presupuestos.findById(presupuestoId)
                .filter(x -> x.getOrden().getId().equals(ordenId))
                .orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado"));
        if (p.getEstado() != EstadoPresupuesto.AUTORIZADO) {
            throw new ReglaNegocioException("Este presupuesto ya no admite decisiones");
        }
        p.registrarDecision(aprobado);
        auditoria.registrarCliente(aprobado ? "APROBAR_PRESUPUESTO" : "RECHAZAR_PRESUPUESTO", "PRESUPUESTO", p.getId(),
                p.getOrden().getCodigo() + " v" + p.getNumeroVersion() + " total " + p.getTotal().toPlainString());
    }

    private Presupuesto editable(Long presupuestoId) {
        Presupuesto p = buscar(presupuestoId);
        acceso.paraGestion(p.getOrden().getId());
        if (!p.isEditable()) {
            throw new ReglaNegocioException("La versión ya fue autorizada y no puede modificarse; cree una nueva versión");
        }
        return p;
    }

    private Presupuesto buscar(Long presupuestoId) {
        return presupuestos.findById(presupuestoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado"));
    }

    private static void validarCantidad(BigDecimal cantidad) {
        if (cantidad == null || cantidad.signum() <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor a cero");
        }
        if (cantidad.compareTo(new BigDecimal("9999")) > 0) {
            throw new ReglaNegocioException("La cantidad es demasiado alta");
        }
    }
}
