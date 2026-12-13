package cl.duoc.taller.presupuestos;

import cl.duoc.taller.ordenes.Orden;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "DIAGNOSTICO")
public class Diagnostico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Column(nullable = false, length = 2000)
    private String descripcion;

    @Column(nullable = false, length = 40)
    private String autor;

    @Column(nullable = false)
    private LocalDateTime fecha;

    protected Diagnostico() {
    }

    public Diagnostico(Orden orden, String descripcion, String autor) {
        this.orden = orden;
        this.descripcion = descripcion;
        this.autor = autor;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public String getDescripcion() { return descripcion; }
    public String getAutor() { return autor; }
    public LocalDateTime getFecha() { return fecha; }
}
