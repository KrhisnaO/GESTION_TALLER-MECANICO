package cl.duoc.taller.service;

import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.enums.EstadoPresupuesto;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.repository.PresupuestoRepository;
import java.math.BigDecimal;
import java.util.Optional;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class SaldoService {

    private final PresupuestoRepository presupuestos;
    private final PagoRepository pagos;

    public SaldoService(PresupuestoRepository presupuestos, PagoRepository pagos) {
        this.presupuestos = presupuestos;
        this.pagos = pagos;
    }

    public Optional<Presupuesto> presupuestoVigente(Long ordenId) {
        return presupuestos.findFirstByOrdenIdAndEstadoOrderByNumeroVersionDesc(ordenId, EstadoPresupuesto.APROBADO);
    }

    public BigDecimal totalAprobado(Long ordenId) {
        return presupuestoVigente(ordenId).map(Presupuesto::getTotal).orElse(BigDecimal.ZERO);
    }

    public BigDecimal totalPagado(Long ordenId) {
        return pagos.totalValido(ordenId);
    }

    public BigDecimal saldo(Long ordenId) {
        return totalAprobado(ordenId).subtract(totalPagado(ordenId));
    }
}
