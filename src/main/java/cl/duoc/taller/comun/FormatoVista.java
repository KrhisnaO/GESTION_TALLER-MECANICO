package cl.duoc.taller.comun;

import java.math.BigDecimal;
import java.time.LocalDateTime;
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
}
