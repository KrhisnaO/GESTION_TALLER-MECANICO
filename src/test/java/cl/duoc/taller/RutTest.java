package cl.duoc.taller;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.taller.clientes.Rut;
import org.junit.jupiter.api.Test;

class RutTest {

    @Test
    void aceptaRutValidoConYSinFormato() {
        assertThat(Rut.esValido("11.111.111-1")).isTrue();
        assertThat(Rut.esValido("76543210-3")).isTrue();
        assertThat(Rut.normalizar("11.111.111-1")).isEqualTo("11111111-1");
    }

    @Test
    void rechazaDigitoVerificadorIncorrecto() {
        assertThat(Rut.esValido("11111111-2")).isFalse();
        assertThat(Rut.esValido("abc")).isFalse();
        assertThat(Rut.esValido("")).isFalse();
    }
}
