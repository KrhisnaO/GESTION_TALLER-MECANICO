package cl.duoc.taller.servicios;

public enum Modalidad {
    FIJO("Precio fijo"),
    POR_HORA("Por hora");

    private final String etiqueta;

    Modalidad(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
