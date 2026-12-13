package cl.duoc.taller.ordenes;

public enum Combustible {
    RESERVA("Reserva"),
    CUARTO("1/4"),
    MEDIO("1/2"),
    TRES_CUARTOS("3/4"),
    LLENO("Lleno");

    private final String etiqueta;

    Combustible(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
