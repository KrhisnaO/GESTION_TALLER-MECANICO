package cl.duoc.taller.util;

import cl.duoc.taller.entity.Orden;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component("fmt")
public class FormatoVista {

    public String pesos(BigDecimal monto) {
        return Formato.pesos(monto);
    }

    public String cantidad(BigDecimal cantidad) {
        return Formato.cantidad(cantidad);
    }

    public String fecha(LocalDateTime fecha) {
        return Formato.fechaHora(fecha);
    }

    public String patente(String patente) {
        if (patente == null || patente.length() != 6) {
            return patente;
        }
        return patente.substring(0, 2) + "·" + patente.substring(2, 4) + "·" + patente.substring(4);
    }

    public String antiguedad(LocalDateTime desde) {
        if (desde == null) {
            return "";
        }
        long minutos = Math.max(0, Duration.between(desde, LocalDateTime.now()).toMinutes());
        if (minutos < 60) {
            return "hace " + minutos + " min";
        }
        if (minutos < 60 * 24) {
            return "hace " + (minutos / 60) + " h";
        }
        long dias = minutos / (60 * 24);
        return "hace " + dias + (dias == 1 ? " día" : " días");
    }

    public int porcentaje(BigDecimal valor, BigDecimal maximo) {
        if (valor == null || maximo == null || maximo.signum() <= 0) {
            return 0;
        }
        return valor.multiply(BigDecimal.valueOf(100)).divide(maximo, 0, RoundingMode.HALF_UP).intValue();
    }

    public String busqueda(Orden orden) {
        String texto = orden.getVehiculo().getPatente() + orden.getCodigo() + orden.getMotivo()
                + orden.getVehiculo().getMarca() + orden.getVehiculo().getModelo()
                + (orden.getMecanico() == null ? "" : orden.getMecanico().getNombre());
        return texto.toLowerCase(Locale.ROOT).replaceAll("[\\s.·-]", "");
    }
}
