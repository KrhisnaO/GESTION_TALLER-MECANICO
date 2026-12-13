package cl.duoc.taller.entity;

import cl.duoc.taller.enums.EstadoPresupuesto;
import jakarta.persistence.CascadeType;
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
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "PRESUPUESTO")
public class Presupuesto {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ORDEN_ID", nullable = false)
    private Orden orden;

    @Column(name = "NUMERO_VERSION", nullable = false)
    private Integer numeroVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EstadoPresupuesto estado = EstadoPresupuesto.BORRADOR;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal tasaImpuesto;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal neto = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal impuesto = BigDecimal.ZERO;

    @Column(nullable = false, precision = 14, scale = 0)
    private BigDecimal total = BigDecimal.ZERO;

    @Column(nullable = false, length = 40)
    private String creadoPor;

    @Column(nullable = false)
    private LocalDateTime fechaCreacion;

    @Column(length = 40)
    private String autorizadoPor;

    private LocalDateTime fechaAutorizacion;

    private LocalDateTime fechaDecision;

    @OneToMany(mappedBy = "presupuesto", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("id")
    private List<DetallePresupuesto> detalles = new ArrayList<>();

    protected Presupuesto() {
    }

    public Presupuesto(Orden orden, int numeroVersion, BigDecimal tasaImpuesto, String creadoPor) {
        this.orden = orden;
        this.numeroVersion = numeroVersion;
        this.tasaImpuesto = tasaImpuesto;
        this.creadoPor = creadoPor;
        this.fechaCreacion = LocalDateTime.now();
    }

    public void agregarDetalle(DetallePresupuesto detalle) {
        detalle.asignarPresupuesto(this);
        detalles.add(detalle);
        recalcular();
    }

    public void quitarDetalle(Long detalleId) {
        detalles.removeIf(d -> d.getId() != null && d.getId().equals(detalleId));
        recalcular();
    }

    public void recalcular() {
        neto = detalles.stream().map(DetallePresupuesto::getSubtotal).reduce(BigDecimal.ZERO, BigDecimal::add);
        impuesto = neto.multiply(tasaImpuesto).setScale(0, RoundingMode.HALF_UP);
        total = neto.add(impuesto);
    }

    public void autorizar(String usuario) {
        this.estado = EstadoPresupuesto.AUTORIZADO;
        this.autorizadoPor = usuario;
        this.fechaAutorizacion = LocalDateTime.now();
    }

    public void registrarDecision(boolean aprobado) {
        this.estado = aprobado ? EstadoPresupuesto.APROBADO : EstadoPresupuesto.RECHAZADO;
        this.fechaDecision = LocalDateTime.now();
    }

    public void reemplazar() {
        this.estado = EstadoPresupuesto.REEMPLAZADO;
    }

    public boolean isEditable() {
        return estado == EstadoPresupuesto.BORRADOR;
    }

    public Long getId() { return id; }
    public Orden getOrden() { return orden; }
    public Integer getNumeroVersion() { return numeroVersion; }
    public EstadoPresupuesto getEstado() { return estado; }
    public BigDecimal getTasaImpuesto() { return tasaImpuesto; }
    public BigDecimal getNeto() { return neto; }
    public BigDecimal getImpuesto() { return impuesto; }
    public BigDecimal getTotal() { return total; }
    public String getCreadoPor() { return creadoPor; }
    public LocalDateTime getFechaCreacion() { return fechaCreacion; }
    public String getAutorizadoPor() { return autorizadoPor; }
    public LocalDateTime getFechaAutorizacion() { return fechaAutorizacion; }
    public LocalDateTime getFechaDecision() { return fechaDecision; }
    public List<DetallePresupuesto> getDetalles() { return detalles; }
}
