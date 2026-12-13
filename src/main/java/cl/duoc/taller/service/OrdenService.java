package cl.duoc.taller.service;

import cl.duoc.taller.dto.OrdenForm;
import cl.duoc.taller.entity.ArchivoOrden;
import cl.duoc.taller.entity.HistorialEstado;
import cl.duoc.taller.entity.NotaOrden;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.entity.Vehiculo;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.ArchivoOrdenRepository;
import cl.duoc.taller.repository.HistorialEstadoRepository;
import cl.duoc.taller.repository.NotaOrdenRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.security.AccesoOrden;
import cl.duoc.taller.security.UsuarioActual;
import cl.duoc.taller.util.Textos;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

@Service
@Transactional
public class OrdenService {

    private static final Map<EstadoOrden, Set<EstadoOrden>> TRANSICIONES = new EnumMap<>(EstadoOrden.class);

    static {
        TRANSICIONES.put(EstadoOrden.RECIBIDA, EnumSet.of(EstadoOrden.EN_DIAGNOSTICO));
        TRANSICIONES.put(EstadoOrden.EN_DIAGNOSTICO, EnumSet.of(EstadoOrden.ESPERANDO_APROBACION, EstadoOrden.EN_REPARACION));
        TRANSICIONES.put(EstadoOrden.ESPERANDO_APROBACION, EnumSet.of(EstadoOrden.EN_DIAGNOSTICO, EstadoOrden.EN_REPARACION));
        TRANSICIONES.put(EstadoOrden.EN_REPARACION, EnumSet.of(EstadoOrden.ESPERANDO_APROBACION, EstadoOrden.LISTA));
        TRANSICIONES.put(EstadoOrden.LISTA, EnumSet.of(EstadoOrden.EN_REPARACION, EstadoOrden.ENTREGADA));
        TRANSICIONES.put(EstadoOrden.ENTREGADA, EnumSet.noneOf(EstadoOrden.class));
    }

    private final OrdenRepository ordenes;
    private final HistorialEstadoRepository historial;
    private final NotaOrdenRepository notas;
    private final ArchivoOrdenRepository archivos;
    private final ClienteService clienteService;
    private final UsuarioService usuarioService;
    private final UsuarioActual usuarioActual;
    private final AccesoOrden acceso;
    private final SaldoService saldoService;
    private final AlmacenArchivos almacen;
    private final AuditoriaService auditoria;

    public OrdenService(OrdenRepository ordenes, HistorialEstadoRepository historial, NotaOrdenRepository notas,
                        ArchivoOrdenRepository archivos, ClienteService clienteService, UsuarioService usuarioService,
                        UsuarioActual usuarioActual, AccesoOrden acceso, SaldoService saldoService,
                        AlmacenArchivos almacen, AuditoriaService auditoria) {
        this.ordenes = ordenes;
        this.historial = historial;
        this.notas = notas;
        this.archivos = archivos;
        this.clienteService = clienteService;
        this.usuarioService = usuarioService;
        this.usuarioActual = usuarioActual;
        this.acceso = acceso;
        this.saldoService = saldoService;
        this.almacen = almacen;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public Map<EstadoOrden, List<Orden>> tablero() {
        Usuario usuario = usuarioActual.obtener();
        List<Orden> abiertas = usuario.tieneRol(Rol.MECANICO)
                ? ordenes.findByMecanicoAndEstadoNotOrderByFechaIngreso(usuario, EstadoOrden.ENTREGADA)
                : ordenes.findByEstadoNotOrderByFechaIngreso(EstadoOrden.ENTREGADA);
        Map<EstadoOrden, List<Orden>> columnas = new LinkedHashMap<>();
        for (EstadoOrden estado : EstadoOrden.values()) {
            if (estado != EstadoOrden.ENTREGADA) {
                columnas.put(estado, abiertas.stream().filter(o -> o.getEstado() == estado).toList());
            }
        }
        return columnas;
    }

    @Transactional(readOnly = true)
    public List<Orden> entregadasRecientes() {
        if (usuarioActual.obtener().tieneRol(Rol.MECANICO)) {
            return List.of();
        }
        return ordenes.findTop20ByEstadoOrderByFechaEntregaDesc(EstadoOrden.ENTREGADA);
    }

    @Transactional(readOnly = true)
    public Orden obtener(Long id) {
        return acceso.paraLectura(id);
    }

    @Transactional(readOnly = true)
    public List<Orden> historialVehiculo(Long vehiculoId) {
        return ordenes.findByVehiculoIdOrderByFechaIngresoDesc(vehiculoId);
    }

    @Transactional(readOnly = true)
    public List<HistorialEstado> historialEstados(Long ordenId) {
        return historial.findByOrdenIdOrderByFechaAsc(ordenId);
    }

    @Transactional(readOnly = true)
    public List<NotaOrden> notas(Long ordenId) {
        return notas.findByOrdenIdOrderByFechaAsc(ordenId);
    }

    @Transactional(readOnly = true)
    public List<ArchivoOrden> archivos(Long ordenId) {
        return archivos.findByOrdenIdOrderByFechaAsc(ordenId);
    }

    @Transactional(readOnly = true)
    public Set<EstadoOrden> siguientesEstados(Orden orden) {
        return TRANSICIONES.get(orden.getEstado());
    }

    public Orden crear(OrdenForm form) {
        exigirGestion();
        Vehiculo vehiculo = clienteService.obtenerVehiculo(form.getVehiculoId());
        if (!vehiculo.isActivo() || !vehiculo.getCliente().isActivo()) {
            throw new ReglaNegocioException("El vehículo o su cliente está desactivado");
        }
        if (ordenes.existsByVehiculoIdAndEstadoNot(vehiculo.getId(), EstadoOrden.ENTREGADA)) {
            throw new ReglaNegocioException("El vehículo ya tiene una orden abierta");
        }
        Orden orden = new Orden();
        orden.setVehiculo(vehiculo);
        orden.setMotivo(form.getMotivo().trim());
        orden.setKilometraje(form.getKilometraje());
        orden.setCombustible(form.getCombustible());
        orden.setPertenencias(Textos.limpiar(form.getPertenencias()));
        orden.setFechaIngreso(LocalDateTime.now());
        orden.setRecibidoPor(usuarioActual.obtener().getUsername());
        if (form.getMecanicoId() != null) {
            orden.setMecanico(mecanicoValido(form.getMecanicoId()));
        }
        ordenes.save(orden);
        historial.save(new HistorialEstado(orden, null, EstadoOrden.RECIBIDA, orden.getRecibidoPor(), "Ingreso del vehículo"));
        auditoria.registrar("CREAR_ORDEN", "ORDEN", orden.getId(), vehiculo.getPatente());
        return orden;
    }

    public void asignar(Long ordenId, Long mecanicoId) {
        Orden orden = acceso.paraGestion(ordenId);
        if (!orden.isAbierta()) {
            throw new ReglaNegocioException("La orden ya fue entregada");
        }
        Usuario mecanico = mecanicoValido(mecanicoId);
        orden.setMecanico(mecanico);
        auditoria.registrar("ASIGNAR_ORDEN", "ORDEN", orden.getId(), mecanico.getUsername());
    }

    public void cambiarEstado(Long ordenId, EstadoOrden nuevo, String observacion) {
        Orden orden = acceso.paraLectura(ordenId);
        Usuario usuario = usuarioActual.obtener();
        EstadoOrden actual = orden.getEstado();

        if (!TRANSICIONES.get(actual).contains(nuevo)) {
            throw new ReglaNegocioException("No se puede pasar de " + actual.getEtiqueta() + " a " + nuevo.getEtiqueta());
        }
        if (nuevo == EstadoOrden.ENTREGADA && usuario.tieneRol(Rol.MECANICO)) {
            throw new AccessDeniedException("La entrega la registra recepción o administración");
        }
        if (nuevo == EstadoOrden.EN_DIAGNOSTICO && orden.getMecanico() == null) {
            throw new ReglaNegocioException("Asigne un mecánico antes de iniciar el diagnóstico");
        }
        if (nuevo == EstadoOrden.EN_REPARACION && saldoService.presupuestoVigente(ordenId).isEmpty()) {
            throw new ReglaNegocioException("La reparación requiere un presupuesto aprobado por el cliente");
        }
        if (nuevo == EstadoOrden.LISTA && !Boolean.TRUE.equals(orden.getControlAprobado())) {
            throw new ReglaNegocioException("Registre un control de calidad satisfactorio antes de marcar la orden como lista");
        }
        if (nuevo == EstadoOrden.ENTREGADA) {
            BigDecimal saldo = saldoService.saldo(ordenId);
            if (saldo.signum() != 0) {
                throw new ReglaNegocioException("No se puede entregar: saldo pendiente de $" + saldo.toPlainString());
            }
            orden.setFechaEntrega(LocalDateTime.now());
        }
        if (actual == EstadoOrden.LISTA && nuevo == EstadoOrden.EN_REPARACION) {
            orden.reiniciarControl();
        }

        orden.setEstado(nuevo);
        historial.save(new HistorialEstado(orden, actual, nuevo, usuario.getUsername(), Textos.limpiar(observacion)));
    }

    public void registrarControl(Long ordenId, boolean aprobado, String observacion) {
        Orden orden = acceso.paraTrabajoTecnico(ordenId);
        if (orden.getEstado() != EstadoOrden.EN_REPARACION) {
            throw new ReglaNegocioException("El control de calidad se registra con la orden en reparación");
        }
        if (!aprobado && (observacion == null || observacion.isBlank())) {
            throw new ReglaNegocioException("Indique la observación del control no satisfactorio");
        }
        String autor = usuarioActual.obtener().getUsername();
        orden.registrarControl(aprobado, Textos.limpiar(observacion), autor);
        auditoria.registrar("CONTROL_CALIDAD", "ORDEN", orden.getId(), aprobado ? "Satisfactorio" : "No satisfactorio");
    }

    public NotaOrden agregarNota(Long ordenId, String texto) {
        Orden orden = acceso.paraLectura(ordenId);
        if (texto == null || texto.isBlank()) {
            throw new ReglaNegocioException("Escriba el contenido de la nota");
        }
        if (texto.length() > 1000) {
            throw new ReglaNegocioException("La nota no puede superar 1000 caracteres");
        }
        return notas.save(new NotaOrden(orden, texto.trim(), usuarioActual.obtener().getUsername()));
    }

    public ArchivoOrden subirArchivo(Long ordenId, MultipartFile archivo) {
        Orden orden = acceso.paraLectura(ordenId);
        AlmacenArchivos.ArchivoGuardado guardado = almacen.guardar(archivo);
        return archivos.save(new ArchivoOrden(orden, guardado.nombreOriginal(), guardado.nombreAlmacenado(),
                guardado.tipoContenido(), guardado.tamano(), usuarioActual.obtener().getUsername()));
    }

    @Transactional(readOnly = true)
    public ArchivoOrden obtenerArchivo(Long ordenId, Long archivoId) {
        acceso.paraLectura(ordenId);
        return archivos.findById(archivoId)
                .filter(a -> a.getOrden().getId().equals(ordenId))
                .orElseThrow(() -> new RecursoNoEncontradoException("Archivo no encontrado"));
    }

    private Usuario mecanicoValido(Long mecanicoId) {
        Usuario mecanico = usuarioService.obtener(mecanicoId);
        if (!mecanico.tieneRol(Rol.MECANICO) || !mecanico.isActivo()) {
            throw new ReglaNegocioException("Seleccione un mecánico activo");
        }
        return mecanico;
    }

    private void exigirGestion() {
        if (usuarioActual.obtener().tieneRol(Rol.MECANICO)) {
            throw new AccessDeniedException("Acción reservada a recepción y administración");
        }
    }
}
