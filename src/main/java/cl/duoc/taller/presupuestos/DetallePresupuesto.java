package cl.duoc.taller.presupuestos;

import cl.duoc.taller.inventario.Repuesto;
import cl.duoc.taller.servicios.Servicio;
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
import java.math.RoundingMode;

@Entity
@Table(name = "DETALLE_PRESUPUESTO")
public class DetallePresupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "PRESUPUESTO_ID", nullable = false)
    private Presupuesto presupuesto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoDetalle tipo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "SERVICIO_ID")
    private Servicio servicio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "REPUESTO_ID")
    private Repuesto repuesto;

    @Column(nullable = false, length = 200)
    private String descripcion;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal cantidad;

    @Column(nullable = false, precision = 12, scale = 0)
    private BigDecimal precioUnitario;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal subtotal;

    protected DetallePresupuesto() {
    }

    public DetallePresupuesto(TipoDetalle tipo, Servicio servicio, Repuesto repuesto, String descripcion,
                              BigDecimal cantidad, BigDecimal precioUnitario) {
        this.tipo = tipo;
        this.servicio = servicio;
        this.repuesto = repuesto;
        this.descripcion = descripcion;
        this.cantidad = cantidad;
        this.precioUnitario = precioUnitario;
        this.subtotal = cantidad.multiply(precioUnitario).setScale(0, RoundingMode.HALF_UP);
    }

    public DetallePresupuesto copiar() {
        return new DetallePresupuesto(tipo, servicio, repuesto, descripcion, cantidad, precioUnitario);
    }

    void asignarPresupuesto(Presupuesto presupuesto) {
        this.presupuesto = presupuesto;
    }

    public Long getId() { return id; }
    public Presupuesto getPresupuesto() { return presupuesto; }
    public TipoDetalle getTipo() { return tipo; }
    public Servicio getServicio() { return servicio; }
    public Repuesto getRepuesto() { return repuesto; }
    public String getDescripcion() { return descripcion; }
    public BigDecimal getCantidad() { return cantidad; }
    public BigDecimal getPrecioUnitario() { return precioUnitario; }
    public BigDecimal getSubtotal() { return subtotal; }
}
