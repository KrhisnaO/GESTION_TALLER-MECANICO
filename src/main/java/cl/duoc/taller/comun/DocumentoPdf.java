package cl.duoc.taller.comun;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;
import org.apache.pdfbox.pdmodel.font.Standard14Fonts;

public class DocumentoPdf implements AutoCloseable {

    private static final float MARGEN = 50;
    private static final float TAMANO = 10;
    private static final float INTERLINEA = 15;

    private final PDDocument documento = new PDDocument();
    private final PDType1Font normal = new PDType1Font(Standard14Fonts.FontName.HELVETICA);
    private final PDType1Font negrita = new PDType1Font(Standard14Fonts.FontName.HELVETICA_BOLD);
    private PDPageContentStream contenido;
    private float y;

    public DocumentoPdf() {
        nuevaPagina();
    }

    public float anchoUtil() {
        return PDRectangle.LETTER.getWidth() - 2 * MARGEN;
    }

    public void titulo(String texto) {
        escribir(texto, negrita, 15, MARGEN);
        y -= INTERLINEA + 6;
    }

    public void subtitulo(String texto) {
        verificarEspacio(INTERLINEA * 2);
        y -= 4;
        escribir(texto, negrita, 11, MARGEN);
        y -= INTERLINEA;
    }

    public void linea(String texto) {
        verificarEspacio(INTERLINEA);
        escribir(texto, normal, TAMANO, MARGEN);
        y -= INTERLINEA;
    }

    public void parrafo(String texto) {
        StringBuilder actual = new StringBuilder();
        for (String palabra : limpiar(texto).split("\\s+")) {
            String candidato = actual.isEmpty() ? palabra : actual + " " + palabra;
            if (ancho(candidato, normal, TAMANO) > anchoUtil() && !actual.isEmpty()) {
                linea(actual.toString());
                actual = new StringBuilder(palabra);
            } else {
                actual = new StringBuilder(candidato);
            }
        }
        if (!actual.isEmpty()) {
            linea(actual.toString());
        }
    }

    public void fila(String[] valores, float[] anchos, boolean[] derecha, boolean enNegrita) {
        verificarEspacio(INTERLINEA);
        PDType1Font fuente = enNegrita ? negrita : normal;
        float x = MARGEN;
        for (int i = 0; i < valores.length; i++) {
            String valor = recortar(limpiar(valores[i]), fuente, anchos[i] - 4);
            float posicion = derecha[i] ? x + anchos[i] - ancho(valor, fuente, TAMANO) : x;
            escribir(valor, fuente, TAMANO, posicion);
            x += anchos[i];
        }
        y -= INTERLINEA;
    }

    public void separador() {
        verificarEspacio(INTERLINEA);
        try {
            contenido.moveTo(MARGEN, y + 10);
            contenido.lineTo(MARGEN + anchoUtil(), y + 10);
            contenido.stroke();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
        y -= 4;
    }

    public void espacio() {
        y -= INTERLINEA / 2;
    }

    public byte[] generar() {
        try {
            contenido.close();
            ByteArrayOutputStream salida = new ByteArrayOutputStream();
            documento.save(salida);
            return salida.toByteArray();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void close() {
        try {
            documento.close();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void nuevaPagina() {
        try {
            if (contenido != null) {
                contenido.close();
            }
            PDPage pagina = new PDPage(PDRectangle.LETTER);
            documento.addPage(pagina);
            contenido = new PDPageContentStream(documento, pagina);
            y = PDRectangle.LETTER.getHeight() - MARGEN;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private void verificarEspacio(float requerido) {
        if (y - requerido < MARGEN) {
            nuevaPagina();
        }
    }

    private void escribir(String texto, PDType1Font fuente, float tamano, float x) {
        try {
            contenido.beginText();
            contenido.setFont(fuente, tamano);
            contenido.newLineAtOffset(x, y);
            contenido.showText(limpiar(texto));
            contenido.endText();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private float ancho(String texto, PDType1Font fuente, float tamano) {
        try {
            return fuente.getStringWidth(limpiar(texto)) / 1000 * tamano;
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private String recortar(String texto, PDType1Font fuente, float maximo) {
        String resultado = texto;
        while (!resultado.isEmpty() && ancho(resultado, fuente, TAMANO) > maximo) {
            resultado = resultado.substring(0, resultado.length() - 1);
        }
        return resultado;
    }

    private static String limpiar(String texto) {
        if (texto == null) {
            return "";
        }
        StringBuilder sb = new StringBuilder(texto.length());
        for (char c : texto.toCharArray()) {
            if (c == '\n' || c == '\r' || c == '\t') {
                sb.append(' ');
            } else if (c >= 0x20 && c <= 0x7E || c >= 0xA1 && c <= 0xFF) {
                sb.append(c);
            } else {
                sb.append('?');
            }
        }
        return sb.toString();
    }
}
