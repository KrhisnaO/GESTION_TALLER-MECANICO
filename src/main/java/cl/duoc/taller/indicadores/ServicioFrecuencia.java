package cl.duoc.taller.indicadores;

import java.math.BigDecimal;

public record ServicioFrecuencia(String servicio, BigDecimal cantidad, long ordenes) {
}
