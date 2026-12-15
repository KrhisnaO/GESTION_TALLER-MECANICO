package cl.duoc.taller.config;

import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.entity.DetallePresupuesto;
import cl.duoc.taller.entity.EnlaceCliente;
import cl.duoc.taller.entity.HistorialEstado;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.entity.Repuesto;
import cl.duoc.taller.entity.Servicio;
import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.entity.Vehiculo;
import cl.duoc.taller.enums.Combustible;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.enums.MetodoPago;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.enums.TipoCliente;
import cl.duoc.taller.enums.TipoDetalle;
import cl.duoc.taller.repository.ClienteRepository;
import cl.duoc.taller.repository.EnlaceClienteRepository;
import cl.duoc.taller.repository.HistorialEstadoRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.repository.PresupuestoRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.repository.ServicioRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import cl.duoc.taller.repository.VehiculoRepository;
import cl.duoc.taller.security.CifradoEnlaces;
import cl.duoc.taller.service.EnlaceService;
import cl.duoc.taller.util.Rut;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@Order(3)
@ConditionalOnProperty(name = "taller.datos-rendimiento", havingValue = "true")
public class DatosRendimiento implements CommandLineRunner {

    private static final Logger LOG = LoggerFactory.getLogger(DatosRendimiento.class);
    private static final int VEHICULOS = 250;
    private static final int ORDENES_ABIERTAS = 200;
    private static final int ENTREGADAS_ADICIONALES = 50;
    private static final String[] NOMBRES = {"Ana", "Benjamín", "Carolina", "Diego", "Fernanda", "Gonzalo",
            "Ignacia", "Javier", "Valentina", "Matías"};
    private static final String[] APELLIDOS = {"González", "Muñoz", "Rojas", "Díaz", "Pérez", "Soto",
            "Contreras", "Silva", "Martínez", "Sepúlveda"};
    private static final EstadoOrden[] ESTADOS_ABIERTOS = {
            EstadoOrden.RECIBIDA, EstadoOrden.EN_DIAGNOSTICO, EstadoOrden.ESPERANDO_APROBACION,
            EstadoOrden.EN_REPARACION, EstadoOrden.LISTA};

    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final ServicioRepository servicios;
    private final RepuestoRepository repuestos;
    private final OrdenRepository ordenes;
    private final HistorialEstadoRepository historial;
    private final PresupuestoRepository presupuestos;
    private final PagoRepository pagos;
    private final EnlaceClienteRepository enlaces;
    private final CifradoEnlaces cifrado;
    private final TransactionTemplate transaccion;
    private final BigDecimal tasaImpuesto;
    private final String urlBase;
    private final String directorioArchivos;

    public DatosRendimiento(UsuarioRepository usuarios, ClienteRepository clientes, VehiculoRepository vehiculos,
                            ServicioRepository servicios, RepuestoRepository repuestos, OrdenRepository ordenes,
                            HistorialEstadoRepository historial, PresupuestoRepository presupuestos,
                            PagoRepository pagos, EnlaceClienteRepository enlaces, CifradoEnlaces cifrado,
                            TransactionTemplate transaccion,
                            @Value("${taller.impuesto}") BigDecimal tasaImpuesto,
                            @Value("${taller.url-base}") String urlBase,
                            @Value("${taller.archivos.directorio}") String directorioArchivos) {
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.servicios = servicios;
        this.repuestos = repuestos;
        this.ordenes = ordenes;
        this.historial = historial;
        this.presupuestos = presupuestos;
        this.pagos = pagos;
        this.enlaces = enlaces;
        this.cifrado = cifrado;
        this.transaccion = transaccion;
        this.tasaImpuesto = tasaImpuesto;
        this.urlBase = urlBase;
        this.directorioArchivos = directorioArchivos;
    }

    @Override
    public void run(String... args) throws IOException {
        if (ordenes.count() >= 500) {
            return;
        }
        List<Usuario> mecanicos = usuarios.findByPerfilCodigoAndActivoTrueOrderByNombre(Rol.MECANICO);
        List<Servicio> catalogo = servicios.findByActivoTrueOrderByNombre();
        List<Repuesto> stock = repuestos.findByActivoTrueOrderByNombre();
        if (mecanicos.isEmpty() || catalogo.size() < 2 || stock.isEmpty()) {
            LOG.warn("Datos de rendimiento omitidos: se requieren mecánicos, servicios y repuestos (active taller.datos-demo)");
            return;
        }
        String token = transaccion.execute(estado -> cargar(mecanicos, catalogo, stock));
        Path archivo = Path.of(directorioArchivos).resolve("enlace-rendimiento.txt");
        Files.createDirectories(archivo.getParent());
        Files.writeString(archivo, urlBase + "/seguimiento/" + token + System.lineSeparator(), StandardCharsets.UTF_8);
        LOG.info("Datos de rendimiento cargados: 500 órdenes. Enlace de prueba guardado en {}", archivo.toAbsolutePath());
    }

    private String cargar(List<Usuario> mecanicos, List<Servicio> catalogo, List<Repuesto> stock) {
        LocalDateTime ahora = LocalDateTime.now();
        Orden ordenConEnlace = null;
        for (int i = 0; i < VEHICULOS; i++) {
            Vehiculo vehiculo = vehiculo(i);
            Usuario mecanico = mecanicos.get(i % mecanicos.size());
            orden(vehiculo, mecanico, EstadoOrden.ENTREGADA, ahora.minusDays(40 + i % 20).minusHours(i % 9), i, catalogo, stock);
            if (i < ENTREGADAS_ADICIONALES) {
                orden(vehiculo, mecanico, EstadoOrden.ENTREGADA, ahora.minusDays(10 + i % 20).minusHours(i % 7), i + 1, catalogo, stock);
            }
            if (i < ORDENES_ABIERTAS) {
                Orden abierta = orden(vehiculo, mecanico, ESTADOS_ABIERTOS[i % ESTADOS_ABIERTOS.length],
                        ahora.minusDays(i % 6).minusHours(i % 11), i + 2, catalogo, stock);
                if (ordenConEnlace == null && abierta.getEstado() == EstadoOrden.EN_REPARACION) {
                    ordenConEnlace = abierta;
                }
            }
        }
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        enlaces.save(new EnlaceCliente(ordenConEnlace, EnlaceService.hash(token), cifrado.cifrar(token),
                ahora.plusDays(30), "admin"));
        return token;
    }

    private Vehiculo vehiculo(int i) {
        Cliente cliente = new Cliente();
        cliente.setTipo(i % 5 == 0 ? TipoCliente.EMPRESA : TipoCliente.PERSONA);
        cliente.setRut(Rut.conDigitoVerificador(40_000_000 + i));
        cliente.setNombre(NOMBRES[i % 10] + " " + APELLIDOS[i / 10 % 10] + " " + APELLIDOS[(i + 3) % 10]);
        cliente.setTelefono(String.format("+5698%07d", i));
        clientes.save(cliente);

        Vehiculo vehiculo = new Vehiculo();
        vehiculo.setCliente(cliente);
        vehiculo.setPatente(String.format("RZ%04d", i));
        vehiculo.setMarca(i % 2 == 0 ? "Toyota" : "Hyundai");
        vehiculo.setModelo(i % 3 == 0 ? "Yaris" : "Accent");
        vehiculo.setAnio(2010 + i % 15);
        return vehiculos.save(vehiculo);
    }

    private Orden orden(Vehiculo vehiculo, Usuario mecanico, EstadoOrden estado, LocalDateTime ingreso, int semilla,
                        List<Servicio> catalogo, List<Repuesto> stock) {
        Orden orden = new Orden();
        orden.setVehiculo(vehiculo);
        orden.setMecanico(mecanico);
        orden.setMotivo("Mantención y revisión general " + (semilla % 7 + 1));
        orden.setKilometraje(20_000 + semilla * 731 % 180_000);
        orden.setCombustible(Combustible.values()[semilla % Combustible.values().length]);
        orden.setFechaIngreso(ingreso);
        orden.setRecibidoPor("recepcion");
        orden.setEstado(estado);
        if (estado.ordinal() >= EstadoOrden.LISTA.ordinal()) {
            orden.registrarControl(true, null, mecanico.getUsername());
        }
        if (estado == EstadoOrden.ENTREGADA) {
            orden.setFechaEntrega(ingreso.plusHours(2 + semilla % 30));
        }
        ordenes.save(orden);
        historial.save(new HistorialEstado(orden, null, estado, "recepcion", "Dato de prueba de rendimiento"));

        if (estado.ordinal() >= EstadoOrden.EN_REPARACION.ordinal()) {
            Presupuesto presupuesto = new Presupuesto(orden, 1, tasaImpuesto, "recepcion");
            Servicio a = catalogo.get(semilla % catalogo.size());
            Servicio b = catalogo.get((semilla + 1) % catalogo.size());
            Repuesto r = stock.get(semilla % stock.size());
            presupuesto.agregarDetalle(new DetallePresupuesto(TipoDetalle.SERVICIO, a, null, a.getNombre(), BigDecimal.ONE, a.getTarifa()));
            presupuesto.agregarDetalle(new DetallePresupuesto(TipoDetalle.SERVICIO, b, null, b.getNombre(), BigDecimal.valueOf(1 + semilla % 2), b.getTarifa()));
            presupuesto.agregarDetalle(new DetallePresupuesto(TipoDetalle.REPUESTO, null, r, r.getNombre(), BigDecimal.valueOf(1 + semilla % 3), r.getPrecioVenta()));
            presupuesto.autorizar("admin");
            presupuesto.registrarDecision(true);
            presupuestos.save(presupuesto);
            BigDecimal monto = estado == EstadoOrden.ENTREGADA ? presupuesto.getTotal() : BigDecimal.valueOf(10_000);
            pagos.save(new Pago(orden, monto, MetodoPago.values()[semilla % MetodoPago.values().length], null, "recepcion"));
        }
        return orden;
    }
}
