package cl.duoc.taller.util;

public final class Rut {

    private Rut() {
    }

    public static String normalizar(String rut) {
        if (rut == null) {
            return "";
        }
        String limpio = rut.replace(".", "").replace("-", "").replace(" ", "").toUpperCase();
        if (limpio.length() < 2) {
            return limpio;
        }
        return limpio.substring(0, limpio.length() - 1) + "-" + limpio.charAt(limpio.length() - 1);
    }

    public static boolean esValido(String rut) {
        String normalizado = normalizar(rut);
        if (!normalizado.matches("\\d{7,8}-[\\dK]")) {
            return false;
        }
        String cuerpo = normalizado.substring(0, normalizado.indexOf('-'));
        char dv = normalizado.charAt(normalizado.length() - 1);
        return dv == calcularDv(cuerpo);
    }

    public static String conDigitoVerificador(int cuerpo) {
        String digitos = String.valueOf(cuerpo);
        return digitos + "-" + calcularDv(digitos);
    }

    private static char calcularDv(String cuerpo) {
        int suma = 0;
        int factor = 2;
        for (int i = cuerpo.length() - 1; i >= 0; i--) {
            suma += Character.getNumericValue(cuerpo.charAt(i)) * factor;
            factor = factor == 7 ? 2 : factor + 1;
        }
        int resto = 11 - (suma % 11);
        if (resto == 11) {
            return '0';
        }
        if (resto == 10) {
            return 'K';
        }
        return Character.forDigit(resto, 10);
    }
}
