package cl.duoc.taller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.AlmacenArchivos;
import java.io.IOException;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.mock.web.MockMultipartFile;

class AlmacenArchivosTest {

    private static final byte[] CABECERA_PNG = {(byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A, 0, 0};

    @TempDir
    Path directorio;

    @Test
    void aceptaImagenPngYQuitaLaRutaDelNombre() throws IOException {
        AlmacenArchivos almacen = new AlmacenArchivos(directorio.toString(), "image/jpeg,image/png", 1024);
        MockMultipartFile foto = new MockMultipartFile("archivo", "C:\\fotos\\ingreso.png", "image/png", CABECERA_PNG);
        AlmacenArchivos.ArchivoGuardado guardado = almacen.guardar(foto);
        assertThat(guardado.tipoContenido()).isEqualTo("image/png");
        assertThat(guardado.nombreOriginal()).isEqualTo("ingreso.png");
        assertThat(almacen.leer(guardado.nombreAlmacenado())).isEqualTo(CABECERA_PNG);
    }

    @Test
    void rechazaArchivoQueNoEsImagenAunqueDigaSerlo() throws IOException {
        AlmacenArchivos almacen = new AlmacenArchivos(directorio.toString(), "image/jpeg,image/png", 1024);
        MockMultipartFile falso = new MockMultipartFile("archivo", "foto.png", "image/png", "texto".getBytes());
        assertThatThrownBy(() -> almacen.guardar(falso)).isInstanceOf(ReglaNegocioException.class);
    }

    @Test
    void rechazaArchivoSobreElLimite() throws IOException {
        AlmacenArchivos almacen = new AlmacenArchivos(directorio.toString(), "image/jpeg,image/png", 5);
        MockMultipartFile grande = new MockMultipartFile("archivo", "foto.png", "image/png", CABECERA_PNG);
        assertThatThrownBy(() -> almacen.guardar(grande))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("tamaño máximo");
    }

    @Test
    void noPermiteLeerFueraDelDirectorio() throws IOException {
        AlmacenArchivos almacen = new AlmacenArchivos(directorio.toString(), "image/jpeg,image/png", 1024);
        assertThatThrownBy(() -> almacen.leer("../secreto.txt")).isInstanceOf(RuntimeException.class);
    }
}
