package cl.duoc.taller.ordenes;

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
@Table(name = "NOTA_ORDEN")
public class NotaOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Column(nullable = false, length = 1000)
    private String texto;

    @Column(nullable = false, length = 40)
    private String autor;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private boolean publicada = false;

    @Column(length = 40)
    private String publicadaPor;

    private LocalDateTime fechaPublicacion;

    protected NotaOrden() {
    }

    public NotaOrden(Orden orden, String texto, String autor) {
        this.orden = orden;
        this.texto = texto;
        this.autor = autor;
        this.fecha = LocalDateTime.now();
    }

    public void publicar(String usuario) {
        this.publicada = true;
        this.publicadaPor = usuario;
        this.fechaPublicacion = LocalDateTime.now();
    }

    public void retirar() {
        this.publicada = false;
        this.publicadaPor = null;
        this.fechaPublicacion = null;
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public String getTexto() { return texto; }
    public String getAutor() { return autor; }
    public LocalDateTime getFecha() { return fecha; }
    public boolean isPublicada() { return publicada; }
    public String getPublicadaPor() { return publicadaPor; }
    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
}
