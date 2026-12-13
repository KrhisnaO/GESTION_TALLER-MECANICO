package cl.duoc.taller.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;

@Entity
@Table(name = "AUDITORIA")
public class Auditoria {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 60)
    private String accion;

    @Column(nullable = false, length = 40)
    private String entidad;

    private Long entidadId;

    @Column(nullable = false, length = 60)
    private String autor;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(length = 500)
    private String detalle;

    protected Auditoria() {
    }

    public Auditoria(String accion, String entidad, Long entidadId, String autor, String detalle) {
        this.accion = accion;
        this.entidad = entidad;
        this.entidadId = entidadId;
        this.autor = autor;
        this.detalle = detalle;
        this.fecha = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public String getAccion() { return accion; }
    public String getEntidad() { return entidad; }
    public Long getEntidadId() { return entidadId; }
    public String getAutor() { return autor; }
    public LocalDateTime getFecha() { return fecha; }
    public String getDetalle() { return detalle; }
}
