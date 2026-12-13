package cl.duoc.taller.indicadores;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record Indicadores(
        LocalDate desde,
        LocalDate hasta,
        BigDecimal cobros,
        long cantidadPagos,
        int ordenesRecibidas,
        int ordenesEntregadas,
        BigDecimal saldoPendiente,
        List<ServicioFrecuencia> servicios,
        BigDecimal promedioHorasAtencion) {
}
