package cl.duoc.taller.presupuestos;

public enum TipoDetalle {
    SERVICIO("Servicio"),
    REPUESTO("Repuesto");

    private final String etiqueta;

    TipoDetalle(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
