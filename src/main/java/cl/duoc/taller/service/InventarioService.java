package cl.duoc.taller.service;

import cl.duoc.taller.dto.RepuestoForm;
import cl.duoc.taller.entity.MovimientoInventario;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Repuesto;
import cl.duoc.taller.enums.TipoMovimiento;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.MovimientoInventarioRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.security.UsuarioActual;
import cl.duoc.taller.util.Textos;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class InventarioService {

    private final RepuestoRepository repuestos;
    private final MovimientoInventarioRepository movimientos;
    private final OrdenRepository ordenes;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public InventarioService(RepuestoRepository repuestos, MovimientoInventarioRepository movimientos,
                             OrdenRepository ordenes, UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.repuestos = repuestos;
        this.movimientos = movimientos;
        this.ordenes = ordenes;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<Repuesto> listar() {
        return repuestos.findAllByOrderByNombre();
    }

    @Transactional(readOnly = true)
    public List<Repuesto> activos() {
        return repuestos.findByActivoTrueOrderByNombre();
    }

    @Transactional(readOnly = true)
    public Repuesto obtener(Long id) {
        return repuestos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Repuesto no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> movimientos(Long repuestoId) {
        return movimientos.findByRepuestoIdOrderByFechaDesc(repuestoId);
    }

    @Transactional(readOnly = true)
    public List<MovimientoInventario> consumosOrden(Long ordenId) {
        return movimientos.findByOrdenIdOrderByFechaAsc(ordenId);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Repuesto crear(RepuestoForm form) {
        Repuesto r = new Repuesto();
        aplicar(r, form);
        repuestos.save(r);
        auditoria.registrar("CREAR_REPUESTO", "REPUESTO", r.getId(), r.getCodigo());
        return r;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Repuesto actualizar(Long id, RepuestoForm form) {
        Repuesto r = obtener(id);
        aplicar(r, form);
        auditoria.registrar("EDITAR_REPUESTO", "REPUESTO", r.getId(), r.getCodigo());
        return r;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void cambiarEstado(Long id, boolean activo) {
        Repuesto r = obtener(id);
        r.setActivo(activo);
        auditoria.registrar(activo ? "ACTIVAR_REPUESTO" : "DESACTIVAR_REPUESTO", "REPUESTO", r.getId(), r.getCodigo());
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public void registrarEntrada(Long repuestoId, int cantidad, String motivo) {
        validarCantidad(cantidad);
        obtener(repuestoId);
        repuestos.sumar(repuestoId, cantidad);
        guardarMovimiento(repuestoId, TipoMovimiento.ENTRADA, cantidad, null, null, motivo);
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public void registrarConsumo(Long repuestoId, Long ordenId, int cantidad, String motivo) {
        validarCantidad(cantidad);
        Repuesto repuesto = obtener(repuestoId);
        if (!repuesto.isActivo()) {
            throw new ReglaNegocioException("El repuesto está desactivado");
        }
        Orden orden = ordenes.findById(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));
        if (!orden.isAbierta()) {
            throw new ReglaNegocioException("La orden ya fue entregada");
        }
        if (repuestos.descontar(repuestoId, cantidad) == 0) {
            throw new ReglaNegocioException("Stock insuficiente para " + repuesto.getNombre());
        }
        guardarMovimiento(repuestoId, TipoMovimiento.CONSUMO, cantidad, ordenId, null, motivo);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void revertirConsumo(Long movimientoId, String motivo) {
        exigirMotivo(motivo);
        MovimientoInventario consumo = movimientos.findById(movimientoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Movimiento no encontrado"));
        if (consumo.getTipo() != TipoMovimiento.CONSUMO || consumo.isRevertido()) {
            throw new ReglaNegocioException("Solo se revierte un consumo que no haya sido revertido");
        }
        consumo.marcarRevertido();
        Long repuestoId = consumo.getRepuesto().getId();
        Long ordenId = consumo.getOrden() == null ? null : consumo.getOrden().getId();
        int cantidad = consumo.getCantidad();
        repuestos.sumar(repuestoId, cantidad);
        guardarMovimiento(repuestoId, TipoMovimiento.REVERSA, cantidad, ordenId, movimientoId, motivo);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public void ajustar(Long repuestoId, int diferencia, String motivo) {
        exigirMotivo(motivo);
        if (diferencia == 0) {
            throw new ReglaNegocioException("El ajuste debe ser distinto de cero");
        }
        obtener(repuestoId);
        if (diferencia > 0) {
            repuestos.sumar(repuestoId, diferencia);
            guardarMovimiento(repuestoId, TipoMovimiento.AJUSTE_POSITIVO, diferencia, null, null, motivo);
        } else {
            if (repuestos.descontar(repuestoId, -diferencia) == 0) {
                throw new ReglaNegocioException("El ajuste dejaría el stock negativo");
            }
            guardarMovimiento(repuestoId, TipoMovimiento.AJUSTE_NEGATIVO, -diferencia, null, null, motivo);
        }
    }

    private void guardarMovimiento(Long repuestoId, TipoMovimiento tipo, int cantidad, Long ordenId,
                                   Long origenId, String motivo) {
        Repuesto repuesto = repuestos.getReferenceById(repuestoId);
        Orden orden = ordenId == null ? null : ordenes.getReferenceById(ordenId);
        MovimientoInventario origen = origenId == null ? null : movimientos.getReferenceById(origenId);
                MovimientoInventario m = movimientos.save(new MovimientoInventario(repuesto, tipo, cantidad, orden, origen,
                usuarioActual.obtener().getUsername(), Textos.limpiar(motivo)));
        auditoria.registrar("MOVIMIENTO_" + tipo.name(), "REPUESTO", repuestoId,
                "Movimiento " + m.getId() + " cantidad " + cantidad);
    }

    private void aplicar(Repuesto r, RepuestoForm form) {
        String codigo = form.getCodigo().trim().toUpperCase();
        repuestos.findByCodigoIgnoreCase(codigo)
                .filter(otro -> !otro.getId().equals(r.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un repuesto con ese código");
                });
        r.setCodigo(codigo);
        r.setNombre(form.getNombre().trim());
        r.setStockMinimo(form.getStockMinimo());
        r.setPrecioVenta(form.getPrecioVenta());
    }

    private static void validarCantidad(int cantidad) {
        if (cantidad <= 0) {
            throw new ReglaNegocioException("La cantidad debe ser mayor a cero");
        }
    }

    private static void exigirMotivo(String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Indique el motivo");
        }
    }
}
