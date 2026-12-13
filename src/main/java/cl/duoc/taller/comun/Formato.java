package cl.duoc.taller.comun;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

public final class Formato {

    private static final DateTimeFormatter FECHA_HORA = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private Formato() {
    }

    public static String pesos(BigDecimal monto) {
        return "$" + numero(monto, "#,##0");
    }

    public static String cantidad(BigDecimal cantidad) {
        return numero(cantidad, "#,##0.##");
    }

    public static String fechaHora(LocalDateTime fecha) {
        return fecha == null ? "" : fecha.format(FECHA_HORA);
    }

    private static String numero(BigDecimal valor, String patron) {
        DecimalFormatSymbols simbolos = new DecimalFormatSymbols();
        simbolos.setGroupingSeparator('.');
        simbolos.setDecimalSeparator(',');
        return new DecimalFormat(patron, simbolos).format(valor == null ? BigDecimal.ZERO : valor);
    }
}
