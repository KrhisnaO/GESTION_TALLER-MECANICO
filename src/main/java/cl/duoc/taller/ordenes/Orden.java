package cl.duoc.taller.ordenes;

import cl.duoc.taller.clientes.Vehiculo;
import cl.duoc.taller.seguridad.Usuario;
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
@Table(name = "ORDEN")
public class Orden {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "VEHICULO_ID", nullable = false)
    private Vehiculo vehiculo;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "MECANICO_ID")
    private Usuario mecanico;

    @Column(nullable = false, length = 500)
    private String motivo;

    @Column(nullable = false)
    private Integer kilometraje;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private Combustible combustible;

    @Column(length = 500)
    private String pertenencias;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private EstadoOrden estado = EstadoOrden.RECIBIDA;

    @Column(nullable = false)
    private LocalDateTime fechaIngreso;

    private LocalDateTime fechaEntrega;

    @Column(nullable = false, length = 40)
    private String recibidoPor;

    private Boolean controlAprobado;

    @Column(length = 500)
    private String controlObservacion;

    @Column(length = 40)
    private String controlAutor;

    private LocalDateTime controlFecha;

    public Long getId() { return id; }
    public Vehiculo getVehiculo() { return vehiculo; }
    public void setVehiculo(Vehiculo vehiculo) { this.vehiculo = vehiculo; }
    public Usuario getMecanico() { return mecanico; }
    public void setMecanico(Usuario mecanico) { this.mecanico = mecanico; }
    public String getMotivo() { return motivo; }
    public void setMotivo(String motivo) { this.motivo = motivo; }
    public Integer getKilometraje() { return kilometraje; }
    public void setKilometraje(Integer kilometraje) { this.kilometraje = kilometraje; }
    public Combustible getCombustible() { return combustible; }
    public void setCombustible(Combustible combustible) { this.combustible = combustible; }
    public String getPertenencias() { return pertenencias; }
    public void setPertenencias(String pertenencias) { this.pertenencias = pertenencias; }
    public EstadoOrden getEstado() { return estado; }
    public void setEstado(EstadoOrden estado) { this.estado = estado; }
    public LocalDateTime getFechaIngreso() { return fechaIngreso; }
    public void setFechaIngreso(LocalDateTime fechaIngreso) { this.fechaIngreso = fechaIngreso; }
    public LocalDateTime getFechaEntrega() { return fechaEntrega; }
    public void setFechaEntrega(LocalDateTime fechaEntrega) { this.fechaEntrega = fechaEntrega; }
    public String getRecibidoPor() { return recibidoPor; }
    public void setRecibidoPor(String recibidoPor) { this.recibidoPor = recibidoPor; }
    public Boolean getControlAprobado() { return controlAprobado; }
    public String getControlObservacion() { return controlObservacion; }
    public String getControlAutor() { return controlAutor; }
    public LocalDateTime getControlFecha() { return controlFecha; }

    public void registrarControl(boolean aprobado, String observacion, String autor) {
        this.controlAprobado = aprobado;
        this.controlObservacion = observacion;
        this.controlAutor = autor;
        this.controlFecha = LocalDateTime.now();
    }

    public void reiniciarControl() {
        this.controlAprobado = null;
        this.controlObservacion = null;
        this.controlAutor = null;
        this.controlFecha = null;
    }

    public boolean isAbierta() {
        return estado != EstadoOrden.ENTREGADA;
    }

    public boolean estaAsignadaA(Usuario usuario) {
        return mecanico != null && usuario != null && mecanico.getId().equals(usuario.getId());
    }

    public String getCodigo() {
        return id == null ? "" : String.format("OT-%05d", id);
    }
}
