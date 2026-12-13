package cl.duoc.taller.portal;

import cl.duoc.taller.ordenes.ArchivoOrden;
import cl.duoc.taller.ordenes.NotaOrden;
import cl.duoc.taller.ordenes.Orden;
import cl.duoc.taller.pagos.Pago;
import cl.duoc.taller.presupuestos.Presupuesto;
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
