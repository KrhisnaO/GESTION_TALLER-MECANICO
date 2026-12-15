package cl.duoc.taller.service;

import cl.duoc.taller.dto.ClienteForm;
import cl.duoc.taller.dto.VehiculoForm;
import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.entity.Vehiculo;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.ClienteRepository;
import cl.duoc.taller.repository.VehiculoRepository;
import cl.duoc.taller.util.Rut;
import cl.duoc.taller.util.Textos;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class ClienteService {

    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final AuditoriaService auditoria;

    public ClienteService(ClienteRepository clientes, VehiculoRepository vehiculos, AuditoriaService auditoria) {
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.auditoria = auditoria;
    }

    @Transactional(readOnly = true)
    public List<Cliente> buscar(String q) {
        if (q == null || q.isBlank()) {
            return clientes.findTop50ByOrderByNombre();
        }
        String termino = q.trim();
        if (Rut.esValido(termino)) {
            termino = Rut.normalizar(termino);
        }
        return clientes.buscar(termino.toLowerCase());
    }

    @Transactional(readOnly = true)
    public Cliente obtener(Long id) {
        return clientes.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Cliente no encontrado"));
    }

    @Transactional(readOnly = true)
    public Vehiculo obtenerVehiculo(Long id) {
        return vehiculos.findById(id)
                .orElseThrow(() -> new RecursoNoEncontradoException("Vehículo no encontrado"));
    }

    @Transactional(readOnly = true)
    public List<Vehiculo> vehiculosActivos() {
        return vehiculos.findByActivoTrueOrderByPatente();
    }

    public Cliente crear(ClienteForm form) {
        Cliente c = new Cliente();
        aplicar(c, form);
        clientes.save(c);
        auditoria.registrar("CREAR_CLIENTE", "CLIENTE", c.getId(), c.getRut());
        return c;
    }

    public Cliente actualizar(Long id, ClienteForm form) {
        Cliente c = obtener(id);
        aplicar(c, form);
        auditoria.registrar("EDITAR_CLIENTE", "CLIENTE", c.getId(), c.getRut());
        return c;
    }

    public void cambiarEstadoCliente(Long id, boolean activo) {
        Cliente c = obtener(id);
        c.setActivo(activo);
        auditoria.registrar(activo ? "ACTIVAR_CLIENTE" : "DESACTIVAR_CLIENTE", "CLIENTE", c.getId(), c.getRut());
    }

    public Vehiculo crearVehiculo(Long clienteId, VehiculoForm form) {
        Cliente cliente = obtener(clienteId);
        if (!cliente.isActivo()) {
            throw new ReglaNegocioException("El cliente está desactivado");
        }
        Vehiculo v = new Vehiculo();
        v.setCliente(cliente);
        aplicar(v, form);
        vehiculos.save(v);
        auditoria.registrar("CREAR_VEHICULO", "VEHICULO", v.getId(), v.getPatente());
        return v;
    }

    public Vehiculo actualizarVehiculo(Long id, VehiculoForm form) {
        Vehiculo v = obtenerVehiculo(id);
        aplicar(v, form);
        auditoria.registrar("EDITAR_VEHICULO", "VEHICULO", v.getId(), v.getPatente());
        return v;
    }

    public void cambiarEstadoVehiculo(Long id, boolean activo) {
        Vehiculo v = obtenerVehiculo(id);
        v.setActivo(activo);
        auditoria.registrar(activo ? "ACTIVAR_VEHICULO" : "DESACTIVAR_VEHICULO", "VEHICULO", v.getId(), v.getPatente());
    }

    public static String normalizarPatente(String patente) {
        return patente == null ? "" : patente.replaceAll("[\\s.-]", "").toUpperCase();
    }

    private void aplicar(Cliente c, ClienteForm form) {
        if (!Rut.esValido(form.getRut())) {
            throw new ReglaNegocioException("El RUT no es válido");
        }
        String rut = Rut.normalizar(form.getRut());
        clientes.findByRut(rut)
                .filter(otro -> !otro.getId().equals(c.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("Ya existe un cliente con ese RUT");
                });
        c.setTipo(form.getTipo());
        c.setRut(rut);
        c.setNombre(form.getNombre().trim());
        c.setTelefono(Textos.limpiar(form.getTelefono()));
        c.setEmail(Textos.limpiar(form.getEmail()));
    }

    private void aplicar(Vehiculo v, VehiculoForm form) {
        String patente = normalizarPatente(form.getPatente());
        if (!patente.matches("[A-Z0-9]{5,6}")) {
            throw new ReglaNegocioException("La patente debe tener 5 o 6 letras o números");
        }
        vehiculos.findByPatente(patente)
                .filter(otro -> !otro.getId().equals(v.getId()))
                .ifPresent(otro -> {
                    throw new ReglaNegocioException("La patente ya está registrada");
                });
        v.setPatente(patente);
        v.setMarca(form.getMarca().trim());
        v.setModelo(form.getModelo().trim());
        v.setAnio(form.getAnio());
        v.setColor(Textos.limpiar(form.getColor()));
    }
}
