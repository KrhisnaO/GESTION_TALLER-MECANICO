package cl.duoc.taller.config;

import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.entity.DetallePresupuesto;
import cl.duoc.taller.entity.Diagnostico;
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
import cl.duoc.taller.repository.DiagnosticoRepository;
import cl.duoc.taller.repository.HistorialEstadoRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.repository.PresupuestoRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.repository.ServicioRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import cl.duoc.taller.repository.VehiculoRepository;
import cl.duoc.taller.util.Rut;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnExpression;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@Order(3)
@ConditionalOnExpression("${taller.datos-demo:false} and ${taller.datos-ampliados:true}")
public class DatosDemoAmpliados implements CommandLineRunner {

    private static final int CUERPO_RUT_INICIAL = 30_000_101;

    private record ClienteFicticio(TipoCliente tipo, String nombre) {
    }

    private record VehiculoFicticio(int cliente, String patente, String marca, String modelo, int anio) {
    }

    private record OrdenFicticia(int vehiculo, EstadoOrden estado, String motivo, int diasDesdeIngreso, int kilometraje) {
    }

    private static final List<ClienteFicticio> CLIENTES = List.of(
            new ClienteFicticio(TipoCliente.PERSONA, "Andrea Muñoz Valdés"),
            new ClienteFicticio(TipoCliente.PERSONA, "Sebastián Torres Araya"),
            new ClienteFicticio(TipoCliente.PERSONA, "Constanza Lagos Fernández"),
            new ClienteFicticio(TipoCliente.PERSONA, "Ignacio Bravo Henríquez"),
            new ClienteFicticio(TipoCliente.PERSONA, "Daniela Castro Riquelme"),
            new ClienteFicticio(TipoCliente.PERSONA, "Tomás Espinoza Vidal"),
            new ClienteFicticio(TipoCliente.PERSONA, "Francisca Morales Paredes"),
            new ClienteFicticio(TipoCliente.PERSONA, "Cristóbal Navarro Pizarro"),
            new ClienteFicticio(TipoCliente.PERSONA, "Javiera Sepúlveda Ortiz"),
            new ClienteFicticio(TipoCliente.PERSONA, "Nicolás Carrasco Molina"),
            new ClienteFicticio(TipoCliente.PERSONA, "Paula Herrera Salinas"),
            new ClienteFicticio(TipoCliente.PERSONA, "Martín Reyes Cárdenas"),
            new ClienteFicticio(TipoCliente.PERSONA, "Valeria Figueroa Tapia"),
            new ClienteFicticio(TipoCliente.PERSONA, "Josefa Gutiérrez Bustos"),
            new ClienteFicticio(TipoCliente.PERSONA, "Matías Alarcón Vega"),
            new ClienteFicticio(TipoCliente.EMPRESA, "Constructora Los Aromos SpA"),
            new ClienteFicticio(TipoCliente.EMPRESA, "Distribuidora Valle Central Ltda."),
            new ClienteFicticio(TipoCliente.EMPRESA, "Transportes Ruta Sur SpA"),
            new ClienteFicticio(TipoCliente.EMPRESA, "Panificadora La Espiga Ltda."),
            new ClienteFicticio(TipoCliente.EMPRESA, "Servicios Agrícolas El Roble SpA"));

    private static final List<VehiculoFicticio> VEHICULOS = List.of(
            new VehiculoFicticio(0, "BCDF10", "Toyota", "Corolla", 2017),
            new VehiculoFicticio(1, "BCDF11", "Kia", "Rio", 2019),
            new VehiculoFicticio(2, "BCDF12", "Nissan", "Versa", 2021),
            new VehiculoFicticio(3, "BCDF13", "Mazda", "3", 2016),
            new VehiculoFicticio(4, "BCDF14", "Suzuki", "Swift", 2020),
            new VehiculoFicticio(5, "BCDF15", "Chevrolet", "Spark", 2015),
            new VehiculoFicticio(6, "BCDF16", "Hyundai", "Tucson", 2018),
            new VehiculoFicticio(7, "BCDF17", "Volkswagen", "Gol", 2014),
            new VehiculoFicticio(8, "BCDF18", "Peugeot", "208", 2022),
            new VehiculoFicticio(9, "BCDF19", "Renault", "Duster", 2019),
            new VehiculoFicticio(10, "BCDF20", "Ford", "Ranger", 2017),
            new VehiculoFicticio(11, "BCDF21", "Mitsubishi", "L200", 2016),
            new VehiculoFicticio(12, "BCDF22", "Subaru", "XV", 2020),
            new VehiculoFicticio(13, "BCDF23", "Honda", "Civic", 2013),
            new VehiculoFicticio(14, "BCDF24", "Chery", "Tiggo 2", 2021),
            new VehiculoFicticio(15, "BCDF25", "Toyota", "Hilux", 2018),
            new VehiculoFicticio(15, "BCDF26", "Toyota", "Hilux", 2020),
            new VehiculoFicticio(16, "BCDF27", "Hyundai", "H-1", 2017),
            new VehiculoFicticio(17, "BCDF28", "Mercedes-Benz", "Sprinter", 2019),
            new VehiculoFicticio(17, "BCDF29", "Iveco", "Daily", 2018),
            new VehiculoFicticio(18, "BCDF30", "Peugeot", "Partner", 2016),
            new VehiculoFicticio(19, "BCDF31", "Nissan", "NP300", 2021),
            new VehiculoFicticio(19, "BCDF32", "Ford", "F-150", 2015),
            new VehiculoFicticio(3, "BCDF33", "Kia", "Morning", 2012));

    private static final List<OrdenFicticia> ORDENES = List.of(
            new OrdenFicticia(0, EstadoOrden.ENTREGADA, "Mantención de los 90.000 km", 28, 90_150),
            new OrdenFicticia(1, EstadoOrden.ENTREGADA, "Cambio de pastillas de freno", 25, 61_300),
            new OrdenFicticia(2, EstadoOrden.ENTREGADA, "Revisión de luces y batería", 21, 24_870),
            new OrdenFicticia(15, EstadoOrden.ENTREGADA, "Mantención de flota, camioneta 1", 18, 132_400),
            new OrdenFicticia(18, EstadoOrden.ENTREGADA, "Alineación y balanceo", 14, 87_020),
            new OrdenFicticia(3, EstadoOrden.LISTA, "Ruido en la suspensión delantera", 6, 118_600),
            new OrdenFicticia(4, EstadoOrden.LISTA, "Cambio de aceite y filtros", 5, 45_210),
            new OrdenFicticia(16, EstadoOrden.LISTA, "Mantención de flota, camioneta 2", 5, 76_900),
            new OrdenFicticia(5, EstadoOrden.EN_REPARACION, "Falla en el embrague", 4, 154_300),
            new OrdenFicticia(6, EstadoOrden.EN_REPARACION, "Testigo de motor encendido", 4, 98_450),
            new OrdenFicticia(17, EstadoOrden.EN_REPARACION, "Pérdida de potencia en subidas", 3, 210_700),
            new OrdenFicticia(19, EstadoOrden.EN_REPARACION, "Frenos traseros con desgaste", 3, 165_200),
            new OrdenFicticia(7, EstadoOrden.ESPERANDO_APROBACION, "Vibración al frenar", 3, 201_330),
            new OrdenFicticia(8, EstadoOrden.ESPERANDO_APROBACION, "Mantención de los 20.000 km", 2, 20_040),
            new OrdenFicticia(20, EstadoOrden.ESPERANDO_APROBACION, "Revisión antes de revisión técnica", 2, 143_800),
            new OrdenFicticia(9, EstadoOrden.EN_DIAGNOSTICO, "Aire acondicionado no enfría", 2, 72_560),
            new OrdenFicticia(10, EstadoOrden.EN_DIAGNOSTICO, "Fuga de aceite bajo el motor", 1, 188_900),
            new OrdenFicticia(21, EstadoOrden.EN_DIAGNOSTICO, "Dirección dura", 1, 39_400),
            new OrdenFicticia(11, EstadoOrden.RECIBIDA, "Ruido al girar el volante", 0, 176_250),
            new OrdenFicticia(12, EstadoOrden.RECIBIDA, "Revisión general por compra", 0, 58_700));

    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final UsuarioRepository usuarios;
    private final ServicioRepository servicios;
    private final RepuestoRepository repuestos;
    private final OrdenRepository ordenes;
    private final HistorialEstadoRepository historial;
    private final DiagnosticoRepository diagnosticos;
    private final PresupuestoRepository presupuestos;
    private final PagoRepository pagos;
    private final TransactionTemplate transaccion;
    private final BigDecimal tasaImpuesto;

    public DatosDemoAmpliados(ClienteRepository clientes, VehiculoRepository vehiculos, UsuarioRepository usuarios,
                              ServicioRepository servicios, RepuestoRepository repuestos, OrdenRepository ordenes,
                              HistorialEstadoRepository historial, DiagnosticoRepository diagnosticos,
                              PresupuestoRepository presupuestos, PagoRepository pagos,
                              TransactionTemplate transaccion,
                              @Value("${taller.impuesto}") BigDecimal tasaImpuesto) {
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.usuarios = usuarios;
        this.servicios = servicios;
        this.repuestos = repuestos;
        this.ordenes = ordenes;
        this.historial = historial;
        this.diagnosticos = diagnosticos;
        this.presupuestos = presupuestos;
        this.pagos = pagos;
        this.transaccion = transaccion;
        this.tasaImpuesto = tasaImpuesto;
    }

    @Override
    public void run(String... args) {
        if (clientes.findByRut(Rut.conDigitoVerificador(CUERPO_RUT_INICIAL)).isPresent()) {
            return;
        }
        List<Usuario> mecanicos = usuarios.findByPerfilCodigoAndActivoTrueOrderByNombre(Rol.MECANICO);
        List<Servicio> catalogo = servicios.findByActivoTrueOrderByNombre();
        List<Repuesto> stock = repuestos.findByActivoTrueOrderByNombre();
        if (mecanicos.isEmpty() || catalogo.isEmpty() || stock.isEmpty()) {
            return;
        }
        transaccion.executeWithoutResult(estado -> cargar(mecanicos, catalogo, stock));
    }

    private void cargar(List<Usuario> mecanicos, List<Servicio> catalogo, List<Repuesto> stock) {
        List<Cliente> clientesGuardados = new ArrayList<>();
        for (int i = 0; i < CLIENTES.size(); i++) {
            clientesGuardados.add(cliente(CLIENTES.get(i), i));
        }
        List<Vehiculo> vehiculosGuardados = VEHICULOS.stream()
                .map(v -> vehiculo(v, clientesGuardados.get(v.cliente())))
                .toList();
        for (int i = 0; i < ORDENES.size(); i++) {
            OrdenFicticia datos = ORDENES.get(i);
            Usuario mecanico = datos.estado() == EstadoOrden.RECIBIDA && i % 2 == 1
                    ? null
                    : mecanicos.get(i % mecanicos.size());
            orden(datos, vehiculosGuardados.get(datos.vehiculo()), mecanico, i,
                    catalogo.get(i % catalogo.size()), stock.get(i % stock.size()));
        }
    }

    private Cliente cliente(ClienteFicticio datos, int indice) {
        Cliente c = new Cliente();
        c.setTipo(datos.tipo());
        c.setRut(Rut.conDigitoVerificador(CUERPO_RUT_INICIAL + indice));
        c.setNombre(datos.nombre());
        c.setTelefono(String.format("+5690000%04d", 100 + indice));
        return clientes.save(c);
    }

    private Vehiculo vehiculo(VehiculoFicticio datos, Cliente cliente) {
        Vehiculo v = new Vehiculo();
        v.setCliente(cliente);
        v.setPatente(datos.patente());
        v.setMarca(datos.marca());
        v.setModelo(datos.modelo());
        v.setAnio(datos.anio());
        return vehiculos.save(v);
    }

    private void orden(OrdenFicticia datos, Vehiculo vehiculo, Usuario mecanico, int indice,
                       Servicio servicio, Repuesto repuesto) {
        EstadoOrden estado = datos.estado();
        LocalDateTime ingreso = LocalDateTime.now().minusDays(datos.diasDesdeIngreso()).minusHours(2 + indice % 5);
        Orden orden = new Orden();
        orden.setVehiculo(vehiculo);
        orden.setMecanico(mecanico);
        orden.setMotivo(datos.motivo());
        orden.setKilometraje(datos.kilometraje());
        orden.setCombustible(Combustible.values()[indice % Combustible.values().length]);
        orden.setFechaIngreso(ingreso);
        orden.setRecibidoPor("recepcion");
        orden.setEstado(estado);
        if (estado.ordinal() >= EstadoOrden.LISTA.ordinal()) {
            orden.registrarControl(true, "Prueba de ruta sin observaciones", mecanico.getUsername());
        }
        if (estado == EstadoOrden.ENTREGADA) {
            orden.setFechaEntrega(ingreso.plusHours(6 + indice * 3));
        }
        ordenes.save(orden);
        historial.save(new HistorialEstado(orden, null, estado, "recepcion", "Dato de demostración"));

        if (estado.ordinal() >= EstadoOrden.EN_DIAGNOSTICO.ordinal()) {
            diagnosticos.save(new Diagnostico(orden, "Revisión inicial: " + datos.motivo().toLowerCase()
                    + ". Se recomienda " + servicio.getNombre().toLowerCase() + " y cambio de "
                    + repuesto.getNombre().toLowerCase() + ".", mecanico.getUsername()));
        }
        if (estado.ordinal() < EstadoOrden.ESPERANDO_APROBACION.ordinal()) {
            return;
        }
        Presupuesto presupuesto = new Presupuesto(orden, 1, tasaImpuesto, "recepcion");
        presupuesto.agregarDetalle(new DetallePresupuesto(TipoDetalle.SERVICIO, servicio, null, servicio.getNombre(),
                BigDecimal.ONE, servicio.getTarifa()));
        presupuesto.agregarDetalle(new DetallePresupuesto(TipoDetalle.REPUESTO, null, repuesto, repuesto.getNombre(),
                BigDecimal.valueOf(1 + indice % 2), repuesto.getPrecioVenta()));
        presupuesto.autorizar("admin");
        if (estado.ordinal() >= EstadoOrden.EN_REPARACION.ordinal()) {
            presupuesto.registrarDecision(true);
        }
        presupuestos.save(presupuesto);

        MetodoPago metodo = MetodoPago.values()[indice % MetodoPago.values().length];
        if (estado == EstadoOrden.ENTREGADA) {
            pagos.save(new Pago(orden, presupuesto.getTotal(), metodo, null, "recepcion"));
        } else if (estado == EstadoOrden.LISTA || estado == EstadoOrden.EN_REPARACION && indice % 2 == 0) {
            pagos.save(new Pago(orden, BigDecimal.valueOf(10_000), metodo, null, "recepcion"));
        }
    }
}
