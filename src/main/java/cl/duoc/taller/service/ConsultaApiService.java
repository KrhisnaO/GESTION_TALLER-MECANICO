package cl.duoc.taller.service;

import cl.duoc.taller.dto.api.ClienteApi;
import cl.duoc.taller.dto.api.EstadoBaseDatos;
import cl.duoc.taller.dto.api.OrdenApi;
import cl.duoc.taller.dto.api.OrdenDetalleApi;
import cl.duoc.taller.dto.api.RepuestoApi;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.repository.ClienteRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.repository.PerfilRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import cl.duoc.taller.repository.VehiculoRepository;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.SQLException;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javax.sql.DataSource;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@PreAuthorize("hasRole('ADMIN')")
@Transactional(readOnly = true)
public class ConsultaApiService {

    private final DataSource dataSource;
    private final OrdenService ordenService;
    private final ClienteService clienteService;
    private final InventarioService inventarioService;
    private final SaldoService saldoService;
    private final PerfilRepository perfiles;
    private final UsuarioRepository usuarios;
    private final ClienteRepository clientes;
    private final VehiculoRepository vehiculos;
    private final OrdenRepository ordenes;
    private final RepuestoRepository repuestos;
    private final PagoRepository pagos;

    public ConsultaApiService(DataSource dataSource, OrdenService ordenService, ClienteService clienteService,
            InventarioService inventarioService, SaldoService saldoService, PerfilRepository perfiles,
            UsuarioRepository usuarios, ClienteRepository clientes, VehiculoRepository vehiculos, OrdenRepository ordenes,
            RepuestoRepository repuestos, PagoRepository pagos) {
        this.dataSource = dataSource;
        this.ordenService = ordenService;
        this.clienteService = clienteService;
        this.inventarioService = inventarioService;
        this.saldoService = saldoService;
        this.perfiles = perfiles;
        this.usuarios = usuarios;
        this.clientes = clientes;
        this.vehiculos = vehiculos;
        this.ordenes = ordenes;
        this.repuestos = repuestos;
        this.pagos = pagos;
    }

    public EstadoBaseDatos estadoBaseDatos() throws SQLException {
        Map<String, Long> registros = new LinkedHashMap<>();
        registros.put("roles", perfiles.count());
        registros.put("usuarios", usuarios.count());
        registros.put("clientes", clientes.count());
        registros.put("vehiculos", vehiculos.count());
        registros.put("ordenes", ordenes.count());
        registros.put("repuestos", repuestos.count());
        registros.put("pagos", pagos.count());
        try (Connection conexion = dataSource.getConnection()) {
            DatabaseMetaData datos = conexion.getMetaData();
            return new EstadoBaseDatos(datos.getDatabaseProductName(), datos.getDatabaseProductVersion(),
                    datos.getUserName(), registros);
        }
    }

    public List<OrdenApi> ordenesAbiertas() {
        return ordenService.tablero().values().stream()
                .flatMap(Collection::stream)
                .map(OrdenApi::desde)
                .toList();
    }

    public OrdenDetalleApi orden(Long id) {
        Orden orden = ordenService.obtener(id);
        return new OrdenDetalleApi(OrdenApi.desde(orden), saldoService.totalAprobado(id),
                saldoService.totalPagado(id), saldoService.saldo(id));
    }

    public List<ClienteApi> clientes(String q) {
        return clienteService.buscar(q).stream().map(ClienteApi::desde).toList();
    }

    public ClienteApi cliente(Long id) {
        return ClienteApi.desde(clienteService.obtener(id));
    }

    public List<RepuestoApi> inventario() {
        return inventarioService.listar().stream().map(RepuestoApi::desde).toList();
    }
}
