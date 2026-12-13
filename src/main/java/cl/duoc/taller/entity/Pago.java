package cl.duoc.taller.entity;

import cl.duoc.taller.enums.MetodoPago;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "PAGO")
public class Pago {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal monto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private MetodoPago metodo;

    @Column(nullable = false)
    private LocalDateTime fechaPago;

    @Column(length = 60)
    private String referencia;

    @Column(nullable = false, length = 40)
    private String autor;

    @Column(nullable = false)
    private boolean anulado = false;

    @Column(length = 40)
    private String anuladoPor;

    private LocalDateTime fechaAnulacion;

    @Column(length = 300)
    private String motivoAnulacion;

    protected Pago() {
    }

    public Pago(Orden orden, BigDecimal monto, MetodoPago metodo, String referencia, String autor) {
        this.orden = orden;
        this.monto = monto;
        this.metodo = metodo;
        this.referencia = referencia;
        this.autor = autor;
        this.fechaPago = LocalDateTime.now();
    }

    public void anular(String usuario, String motivo) {
        this.anulado = true;
        this.anuladoPor = usuario;
        this.motivoAnulacion = motivo;
        this.fechaAnulacion = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public BigDecimal getMonto() { return monto; }
    public MetodoPago getMetodo() { return metodo; }
    public LocalDateTime getFechaPago() { return fechaPago; }
    public String getReferencia() { return referencia; }
    public String getAutor() { return autor; }
    public boolean isAnulado() { return anulado; }
    public String getAnuladoPor() { return anuladoPor; }
    public LocalDateTime getFechaAnulacion() { return fechaAnulacion; }
    public String getMotivoAnulacion() { return motivoAnulacion; }

    public String getNumeroComprobante() {
        return id == null ? "" : String.format("CI-%06d", id);
    }
}
