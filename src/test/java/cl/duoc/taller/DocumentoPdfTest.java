package cl.duoc.taller;

import static org.assertj.core.api.Assertions.assertThat;

import cl.duoc.taller.util.DocumentoPdf;
import java.nio.charset.StandardCharsets;
import org.junit.jupiter.api.Test;

class DocumentoPdfTest {

    @Test
    void generaPdfConTextoEnEspanolYVariasPaginas() {
        byte[] pdf;
        try (DocumentoPdf documento = new DocumentoPdf()) {
            documento.titulo("Presupuesto OT-00001 - Versión 1");
            for (int i = 0; i < 80; i++) {
                documento.linea("Línea de detalle número " + i + " con ñ y tildes");
            }
            pdf = documento.generar();
        }
        assertThat(new String(pdf, 0, 5, StandardCharsets.US_ASCII)).isEqualTo("%PDF-");
        assertThat(pdf.length).isGreaterThan(1000);
    }
}
