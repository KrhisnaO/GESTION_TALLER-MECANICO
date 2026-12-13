package cl.duoc.taller.util;

public final class Textos {

    private Textos() {
    }

    public static String limpiar(String valor) {
        return valor == null || valor.isBlank() ? null : valor.trim();
    }
}
