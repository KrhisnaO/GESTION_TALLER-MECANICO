package cl.duoc.taller.entity;

import cl.duoc.taller.enums.TipoMovimiento;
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
import java.time.LocalDateTime;

@Entity
@Table(name = "MOVIMIENTO_INVENTARIO")
public class MovimientoInventario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "REPUESTO_ID", nullable = false)
    private Repuesto repuesto;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TipoMovimiento tipo;

    @Column(nullable = false)
    private Integer cantidad;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "ORDEN_ID")
    private Orden orden;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MOVIMIENTO_ORIGEN_ID")
    private MovimientoInventario movimientoOrigen;

    @Column(nullable = false)
    private boolean revertido = false;

    @Column(nullable = false, length = 40)
    private String autor;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(length = 300)
    private String motivo;

    protected MovimientoInventario() {
    }

    public MovimientoInventario(Repuesto repuesto, TipoMovimiento tipo, int cantidad, Orden orden,
                                MovimientoInventario origen, String autor, String motivo) {
        this.repuesto = repuesto;
        this.tipo = tipo;
        this.cantidad = cantidad;
        this.orden = orden;
        this.movimientoOrigen = origen;
        this.autor = autor;
        this.motivo = motivo;
        this.fecha = LocalDateTime.now();
    }

    public void marcarRevertido() {
        this.revertido = true;
    }

    public Long getId() { return id; }
    public Repuesto getRepuesto() { return repuesto; }
    public TipoMovimiento getTipo() { return tipo; }
    public Integer getCantidad() { return cantidad; }
    public Orden getOrden() { return orden; }
    public MovimientoInventario getMovimientoOrigen() { return movimientoOrigen; }
    public boolean isRevertido() { return revertido; }
    public String getAutor() { return autor; }
    public LocalDateTime getFecha() { return fecha; }
    public String getMotivo() { return motivo; }
}
