package cl.duoc.taller.dto.api;

import java.math.BigDecimal;

public record OrdenDetalleApi(OrdenApi orden, BigDecimal totalAprobado, BigDecimal totalPagado, BigDecimal saldo) {
}
