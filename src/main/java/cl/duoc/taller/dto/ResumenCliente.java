package cl.duoc.taller.dto;

import cl.duoc.taller.entity.ArchivoOrden;
import cl.duoc.taller.entity.NotaOrden;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.entity.Presupuesto;
import java.math.BigDecimal;
import java.util.List;

public record ResumenCliente(
        Orden orden,
        List<NotaOrden> notas,
        List<ArchivoOrden> archivos,
        List<Presupuesto> presupuestos,
        List<Pago> pagos,
        BigDecimal totalAprobado,
        BigDecimal totalPagado,
        BigDecimal saldo) {
}
