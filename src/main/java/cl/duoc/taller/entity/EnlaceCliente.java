package cl.duoc.taller.entity;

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
@Table(name = "ENLACE_CLIENTE")
public class EnlaceCliente {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(length = 200)
    private String tokenCifrado;

    @Column(nullable = false)
    private LocalDateTime vence;

    @Column(nullable = false)
    private boolean revocado = false;

    @Column(nullable = false, length = 40)
    private String creadoPor;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(length = 40)
    private String revocadoPor;

    private LocalDateTime fechaRevocacion;

    protected EnlaceCliente() {
    }

    public EnlaceCliente(Orden orden, String tokenHash, String tokenCifrado, LocalDateTime vence, String creadoPor) {
        this.orden = orden;
        this.tokenHash = tokenHash;
        this.tokenCifrado = tokenCifrado;
        this.vence = vence;
        this.creadoPor = creadoPor;
        this.fechaCreacion = LocalDateTime.now();
    }

    public void revocar(String usuario) {
        this.revocado = true;
        this.revocadoPor = usuario;
        this.fechaRevocacion = LocalDateTime.now();
    }

    public boolean isVigente() {
        return !revocado && LocalDateTime.now().isBefore(vence);
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public String getTokenHash() { return tokenHash; }
    public String getTokenCifrado() { return tokenCifrado; }
    public LocalDateTime getVence() { return vence; }
    public boolean isRevocado() { return revocado; }
    public String getCreadoPor() { return creadoPor; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public String getRevocadoPor() { return revocadoPor; }
    public LocalDateTime getFechaRevocacion() { return fechaRevocacion; }
}
