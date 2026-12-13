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
@Table(name = "ARCHIVO_ORDEN")
public class ArchivoOrden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Column(nullable = false, length = 200)
    private String nombreOriginal;

    @Column(nullable = false, unique = true, length = 80)
    private String nombreAlmacenado;

    @Column(nullable = false, length = 60)
    private String tipoContenido;

    @Column(nullable = false)
    private Long tamano;

    @Column(nullable = false, length = 40)
    private String autor;

    @Column(nullable = false)
    private LocalDateTime fecha;

    @Column(nullable = false)
    private boolean publicado = false;

    @Column(length = 40)
    private String publicadoPor;

    private LocalDateTime fechaPublicacion;

    protected ArchivoOrden() {
    }

    public ArchivoOrden(Orden orden, String nombreOriginal, String nombreAlmacenado,
                        String tipoContenido, long tamano, String autor) {
        this.orden = orden;
        this.nombreOriginal = nombreOriginal;
        this.nombreAlmacenado = nombreAlmacenado;
        this.tipoContenido = tipoContenido;
        this.tamano = tamano;
        this.autor = autor;
        this.fecha = LocalDateTime.now();
    }

    public void publicar(String usuario) {
        this.publicado = true;
        this.publicadoPor = usuario;
        this.fechaPublicacion = LocalDateTime.now();
    }

    public void retirar() {
        this.publicado = false;
        this.publicadoPor = null;
        this.fechaPublicacion = null;
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public String getNombreOriginal() { return nombreOriginal; }
    public String getNombreAlmacenado() { return nombreAlmacenado; }
    public String getTipoContenido() { return tipoContenido; }
    public Long getTamano() { return tamano; }
    public String getAutor() { return autor; }
    public LocalDateTime getFecha() { return fecha; }
    public boolean isPublicado() { return publicado; }
    public String getPublicadoPor() { return publicadoPor; }
    public LocalDateTime getFechaPublicacion() { return fechaPublicacion; }
}
