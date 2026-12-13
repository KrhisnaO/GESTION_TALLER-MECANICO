package cl.duoc.taller;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.taller.util.FormatoVista;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class FormatoVistaTest {

    private final FormatoVista fmt = new FormatoVista();

    @Test
    void formateaPatenteChilenaDeSeisCaracteres() {
        assertThat(fmt.patente("ABCD12")).isEqualTo("AB·CD·12");
        assertThat(fmt.patente("AB123")).isEqualTo("AB123");
    }

    @Test
    void formateaMontosEnPesosChilenos() {
        assertThat(fmt.pesos(new BigDecimal("47600"))).isEqualTo("$47.600");
        assertThat(fmt.pesos(BigDecimal.ZERO)).isEqualTo("$0");
    }

    @Test
    void calculaPorcentajeSinDividirPorCero() {
        assertThat(fmt.porcentaje(new BigDecimal("1"), new BigDecimal("3"))).isEqualTo(33);
        assertThat(fmt.porcentaje(new BigDecimal("3"), BigDecimal.ZERO)).isZero();
    }
}
