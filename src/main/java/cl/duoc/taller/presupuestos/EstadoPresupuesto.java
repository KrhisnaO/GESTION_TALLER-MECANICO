package cl.duoc.taller.presupuestos;

public enum EstadoPresupuesto {
    BORRADOR("Borrador"),
    AUTORIZADO("Enviado al cliente"),
    APROBADO("Aprobado por el cliente"),
    RECHAZADO("Rechazado por el cliente"),
    REEMPLAZADO("Reemplazado");

    private final String etiqueta;

    EstadoPresupuesto(String etiqueta) {
        this.etiqueta = etiqueta;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public boolean isVisibleCliente() {
        return this == AUTORIZADO || this == APROBADO || this == RECHAZADO;
    }
}
