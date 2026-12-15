package cl.duoc.taller.config;

import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.entity.HistorialEstado;
import cl.duoc.taller.entity.MovimientoInventario;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Repuesto;
import cl.duoc.taller.entity.Servicio;
import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.entity.Vehiculo;
import cl.duoc.taller.enums.Combustible;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.enums.Modalidad;
import cl.duoc.taller.enums.Rol;
import cl.duoc.taller.enums.TipoCliente;
import cl.duoc.taller.enums.TipoMovimiento;
import cl.duoc.taller.repository.ClienteRepository;
import cl.duoc.taller.repository.HistorialEstadoRepository;
import cl.duoc.taller.repository.MovimientoInventarioRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PerfilRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.repository.ServicioRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import cl.duoc.taller.repository.VehiculoRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

@Component
@Order(2)
@ConditionalOnProperty(name = "taller.datos-demo", havingValue = "true")
public class DatosDemo implements CommandLineRunner {

    static final String CLAVE_DEMO = "Taller2026";

    private final UsuarioRepository usuarios;
    private final PerfilRepository perfiles;
    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final ServicioRepository servicios;
    private final RepuestoRepository repuestos;
    private final MovimientoInventarioRepository movimientos;
    private final OrdenRepository ordenes;
    private final HistorialEstadoRepository historial;
    private final PasswordEncoder passwordEncoder;
    private final TransactionTemplate transaccion;

    public DatosDemo(UsuarioRepository usuarios, PerfilRepository perfiles, ClienteRepository clientes, VehiculoRepository vehiculos,
                     ServicioRepository servicios, RepuestoRepository repuestos,
                     MovimientoInventarioRepository movimientos, OrdenRepository ordenes,
                     HistorialEstadoRepository historial, PasswordEncoder passwordEncoder,
                     TransactionTemplate transaccion) {
        this.usuarios = usuarios;
        this.perfiles = perfiles;
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.servicios = servicios;
        this.repuestos = repuestos;
        this.movimientos = movimientos;
        this.ordenes = ordenes;
        this.historial = historial;
        this.passwordEncoder = passwordEncoder;
        this.transaccion = transaccion;
    }

    @Override
    public void run(String... args) {
        if (usuarios.count() > 0) {
            return;
        }
        transaccion.executeWithoutResult(estado -> cargar());
    }

    private void cargar() {
        usuario("admin", "Patricia Fuentes Rojas", Rol.ADMIN);
        usuario("recepcion", "Camila Soto Herrera", Rol.RECEPCION);
        Usuario mecanico1 = usuario("mecanico1", "Rodrigo Vergara Muñoz", Rol.MECANICO);
        usuario("mecanico2", "Felipe Contreras Díaz", Rol.MECANICO);

        servicio("Cambio de aceite y filtro", Modalidad.FIJO, "25000");
        servicio("Alineación y balanceo", Modalidad.FIJO, "20000");
        servicio("Mano de obra mecánica", Modalidad.POR_HORA, "18000");
        servicio("Diagnóstico con escáner", Modalidad.FIJO, "15000");

        Repuesto filtro = repuesto("FIL-ACE-01", "Filtro de aceite", 5, "6500");
        Repuesto aceite = repuesto("ACE-10W40", "Aceite 10W40 (litro)", 10, "7900");
        Repuesto pastillas = repuesto("PAS-FRE-01", "Pastillas de freno delanteras", 2, "28000");

        Cliente c1 = cliente(TipoCliente.PERSONA, "11111111-1", "María José Pérez Lagos", "+56900000001");
        Cliente c2 = cliente(TipoCliente.PERSONA, "22222222-2", "Juan Carlos Rivas Torres", "+56900000002");
        Cliente c3 = cliente(TipoCliente.EMPRESA, "76543210-3", "Transportes Cordillera Central SpA", "+56900000003");

        Vehiculo v1 = vehiculo(c1, "ABCD12", "Toyota", "Yaris", 2018);
        vehiculo(c1, "EFGH34", "Chevrolet", "Sail", 2016);
        Vehiculo v3 = vehiculo(c2, "IJKL56", "Hyundai", "Accent", 2020);
        vehiculo(c3, "MNOP78", "Peugeot", "Partner", 2019);

        orden(v1, "Ruido al frenar", 85400, null);
        orden(v3, "Mantención de los 60.000 km", 60120, mecanico1);

        stockInicial(filtro, 12);
        stockInicial(aceite, 40);
        stockInicial(pastillas, 4);
    }

    private Usuario usuario(String username, String nombre, Rol rol) {
        Usuario u = new Usuario();
        u.setUsername(username);
        u.setNombre(nombre);
        u.setPerfil(perfiles.obtener(rol));
        u.setPassword(passwordEncoder.encode(CLAVE_DEMO));
        return usuarios.save(u);
    }

    private void servicio(String nombre, Modalidad modalidad, String tarifa) {
        Servicio s = new Servicio();
        s.setNombre(nombre);
        s.setModalidad(modalidad);
        s.setTarifa(new BigDecimal(tarifa));
        servicios.save(s);
    }

    private Repuesto repuesto(String codigo, String nombre, int minimo, String precio) {
        Repuesto r = new Repuesto();
        r.setCodigo(codigo);
        r.setNombre(nombre);
        r.setStockMinimo(minimo);
        r.setPrecioVenta(new BigDecimal(precio));
        return repuestos.save(r);
    }

    private void stockInicial(Repuesto r, int cantidad) {
        movimientos.save(new MovimientoInventario(r, TipoMovimiento.ENTRADA, cantidad, null, null, "admin", "Stock inicial"));
        repuestos.sumar(r.getId(), cantidad);
    }

    private Cliente cliente(TipoCliente tipo, String rut, String nombre, String telefono) {
        Cliente c = new Cliente();
        c.setTipo(tipo);
        c.setRut(rut);
        c.setNombre(nombre);
        c.setTelefono(telefono);
        return clientes.save(c);
    }

    private Vehiculo vehiculo(Cliente cliente, String patente, String marca, String modelo, int anio) {
        Vehiculo v = new Vehiculo();
        v.setCliente(cliente);
        v.setPatente(patente);
        v.setMarca(marca);
        v.setModelo(modelo);
        v.setAnio(anio);
        return vehiculos.save(v);
    }

    private void orden(Vehiculo vehiculo, String motivo, int km, Usuario mecanico) {
        Orden o = new Orden();
        o.setVehiculo(vehiculo);
        o.setMotivo(motivo);
        o.setKilometraje(km);
        o.setCombustible(Combustible.MEDIO);
        o.setFechaIngreso(LocalDateTime.now().minusHours(3));
        o.setRecibidoPor("recepcion");
        o.setMecanico(mecanico);
        o.setEstado(EstadoOrden.RECIBIDA);
        ordenes.save(o);
        historial.save(new HistorialEstado(o, null, EstadoOrden.RECIBIDA, "recepcion", "Ingreso del vehículo"));
    }
}
