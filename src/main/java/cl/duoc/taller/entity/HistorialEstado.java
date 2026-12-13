package cl.duoc.taller.entity;

import cl.duoc.taller.enums.EstadoOrden;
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
@Table(name = "HISTORIAL_ESTADO")
public class HistorialEstado {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private EstadoOrden estadoAnterior;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoOrden estadoNuevo;

    @Column(nullable = false, length = 40)
    private String autor;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(length = 300)
    private String observacion;

    protected HistorialEstado() {
    }

    public HistorialEstado(Orden orden, EstadoOrden anterior, EstadoOrden nuevo, String autor, String observacion) {
        this.orden = orden;
        this.estadoAnterior = anterior;
        this.estadoNuevo = nuevo;
        this.autor = autor;
        this.observacion = observacion;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public EstadoOrden getEstadoAnterior() { return estadoAnterior; }
    public EstadoOrden getEstadoNuevo() { return estadoNuevo; }
    public String getAutor() { return autor; }
    public LocalDateTime getFecha() { return fecha; }
    public String getObservacion() { return observacion; }
}
