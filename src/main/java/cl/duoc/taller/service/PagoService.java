package cl.duoc.taller.service;

import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.enums.MetodoPago;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.security.UsuarioActual;
import cl.duoc.taller.util.Textos;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class PagoService {

    private final PagoRepository pagos;
    private final OrdenRepository ordenes;
    private final SaldoService saldoService;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public PagoService(PagoRepository pagos, OrdenRepository ordenes, SaldoService saldoService,
                       UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.pagos = pagos;
        this.ordenes = ordenes;
        this.saldoService = saldoService;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public List<Pago> pagosDeOrden(Long ordenId) {
        return pagos.findByOrdenIdOrderByFechaPagoAsc(ordenId);
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public Pago obtener(Long pagoId) {
        return pagos.findById(pagoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Pago no encontrado"));
    }

    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public Pago registrar(Long ordenId, BigDecimal monto, MetodoPago metodo, String referencia) {
        Orden orden = ordenes.bloquear(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));
        if (metodo == null) {
            throw new ReglaNegocioException("Seleccione el método de pago");
        }
        if (monto == null || monto.signum() <= 0) {
            throw new ReglaNegocioException("El monto debe ser mayor a cero");
        }
        if (monto.stripTrailingZeros().scale() > 0) {
            throw new ReglaNegocioException("Ingrese el monto en pesos, sin decimales");
        }
        if (saldoService.presupuestoVigente(ordenId).isEmpty()) {
            throw new ReglaNegocioException("La orden no tiene un presupuesto aprobado");
        }
        BigDecimal saldo = saldoService.saldo(ordenId);
        if (monto.compareTo(saldo) > 0) {
            throw new ReglaNegocioException("El monto supera el saldo pendiente de $" + saldo.toPlainString());
        }
        String ref = Textos.limpiar(referencia);
        if (ref != null && ref.length() > 60) {
            throw new ReglaNegocioException("La referencia no puede superar 60 caracteres");
        }
        Pago pago = pagos.save(new Pago(orden, monto, metodo, ref, usuarioActual.obtener().getUsername()));
        auditoria.registrar("REGISTRAR_PAGO", "PAGO", pago.getId(), orden.getCodigo() + " $" + monto.toPlainString());
        return pago;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Long anular(Long pagoId, String motivo) {
        if (motivo == null || motivo.isBlank()) {
            throw new ReglaNegocioException("Indique el motivo de la anulación");
        }
        Pago pago = obtener(pagoId);
        ordenes.bloquear(pago.getOrden().getId());
        if (pago.isAnulado()) {
            throw new ReglaNegocioException("El pago ya está anulado");
        }
        pago.anular(usuarioActual.obtener().getUsername(), motivo.trim());
        auditoria.registrar("ANULAR_PAGO", "PAGO", pago.getId(), motivo.trim());
        return pago.getOrden().getId();
    }
}
