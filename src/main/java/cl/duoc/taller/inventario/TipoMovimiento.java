package cl.duoc.taller.inventario;

public enum TipoMovimiento {
    ENTRADA("Entrada", 1),
    CONSUMO("Consumo", -1),
    REVERSA("Reversa de consumo", 1),
    AJUSTE_POSITIVO("Ajuste positivo", 1),
    AJUSTE_NEGATIVO("Ajuste negativo", -1);

    private final String etiqueta;
    private final int signo;

    TipoMovimiento(String etiqueta, int signo) {
        this.etiqueta = etiqueta;
        this.signo = signo;
    }

    public String getEtiqueta() {
        return etiqueta;
    }

    public int getSigno() {
        return signo;
    }
}
