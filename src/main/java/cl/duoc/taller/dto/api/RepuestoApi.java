package cl.duoc.taller.dto.api;

import cl.duoc.taller.entity.Repuesto;
import java.math.BigDecimal;

public record RepuestoApi(
        Long id,
        String codigo,
        String nombre,
        Integer stock,
        Integer stockMinimo,
        boolean bajoMinimo,
        BigDecimal precioVenta,
        boolean activo) {

    public static RepuestoApi desde(Repuesto repuesto) {
        return new RepuestoApi(repuesto.getId(), repuesto.getCodigo(), repuesto.getNombre(),
                repuesto.getStock(), repuesto.getStockMinimo(), repuesto.isBajoMinimo(),
                repuesto.getPrecioVenta(), repuesto.isActivo());
    }
}
