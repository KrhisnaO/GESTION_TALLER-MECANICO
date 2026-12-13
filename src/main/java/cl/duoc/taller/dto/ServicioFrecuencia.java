package cl.duoc.taller.dto;

import java.math.BigDecimal;

public record ServicioFrecuencia(String servicio, BigDecimal cantidad, long ordenes) {
}
