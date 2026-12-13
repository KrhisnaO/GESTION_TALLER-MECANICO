package cl.duoc.taller.enums;

public enum Rol {
    ADMIN("Administración"),
    RECEPCION("Recepción"),
    MECANICO("Mecánico");

    private final String etiqueta;

    Rol(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
