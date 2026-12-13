package cl.duoc.taller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.taller.security.CifradoEnlaces;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class CifradoEnlacesTest {

    private static final String CLAVE = Base64.getEncoder().encodeToString(new byte[32]);

    @Test
    void descifraLoMismoQueCifra() {
        CifradoEnlaces cifrado = new CifradoEnlaces(CLAVE);
        String token = "token-de-prueba-0123456789";
        String guardado = cifrado.cifrar(token);
        assertThat(guardado).doesNotContain(token);
        assertThat(cifrado.descifrar(guardado)).isEqualTo(token);
    }

    @Test
    void cadaCifradoEsDistinto() {
        CifradoEnlaces cifrado = new CifradoEnlaces(CLAVE);
        assertThat(cifrado.cifrar("mismo")).isNotEqualTo(cifrado.cifrar("mismo"));
    }

    @Test
    void rechazaClaveDeLargoIncorrecto() {
        String corta = Base64.getEncoder().encodeToString(new byte[16]);
        assertThatThrownBy(() -> new CifradoEnlaces(corta)).isInstanceOf(IllegalStateException.class);
    }
}
