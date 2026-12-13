package cl.duoc.taller.seguridad;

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
