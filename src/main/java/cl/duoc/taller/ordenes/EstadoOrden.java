package cl.duoc.taller.ordenes;

public enum EstadoOrden {
    RECIBIDA("Recibida"),
    EN_DIAGNOSTICO("En diagnóstico"),
    ESPERANDO_APROBACION("Esperando aprobación"),
    EN_REPARACION("En reparación"),
    LISTA("Lista para entrega"),
    ENTREGADA("Entregada");

    private final String etiqueta;

    EstadoOrden(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }
}
