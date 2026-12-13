package cl.duoc.taller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import cl.duoc.taller.dto.ClienteForm;
import cl.duoc.taller.dto.Indicadores;
import cl.duoc.taller.dto.OrdenForm;
import cl.duoc.taller.dto.RepuestoForm;
import cl.duoc.taller.dto.ServicioForm;
import cl.duoc.taller.dto.ServicioFrecuencia;
import cl.duoc.taller.dto.VehiculoForm;
import cl.duoc.taller.entity.MovimientoInventario;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.entity.Servicio;
import cl.duoc.taller.entity.Vehiculo;
import cl.duoc.taller.enums.Combustible;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.enums.MetodoPago;
import cl.duoc.taller.enums.Modalidad;
import cl.duoc.taller.enums.TipoCliente;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.UsuarioRepository;
import cl.duoc.taller.service.ClienteService;
import cl.duoc.taller.service.EnlaceService;
import cl.duoc.taller.service.IndicadoresService;
import cl.duoc.taller.service.InventarioService;
import cl.duoc.taller.service.OrdenService;
import cl.duoc.taller.service.PagoService;
import cl.duoc.taller.service.PresupuestoService;
import cl.duoc.taller.service.SaldoService;
import cl.duoc.taller.service.ServicioService;
import cl.duoc.taller.util.Rut;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@ActiveProfiles({"dev", "test"})
@Transactional
class FlujoOrdenTest {

    private static final AtomicInteger SECUENCIA = new AtomicInteger(10);

    @Autowired private UserDetailsService userDetailsService;
    @Autowired private UsuarioRepository usuarios;
    @Autowired private ClienteService clienteService;
    @Autowired private ServicioService servicioService;
    @Autowired private OrdenService ordenService;
    @Autowired private PresupuestoService presupuestoService;
    @Autowired private PagoService pagoService;
    @Autowired private SaldoService saldoService;
    @Autowired private InventarioService inventarioService;
    @Autowired private EnlaceService enlaceService;
    @Autowired private IndicadoresService indicadoresService;
    @Autowired private OrdenRepository ordenRepository;

    @AfterEach
    void limpiarSesion() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void cp11Cp12CalculoYNuevaVersionAcumulada() {
        Orden orden = ordenNueva();
        Servicio base = servicio("Servicio base CP11", "40000");
        Servicio adicional = servicio("Trabajo adicional CP12", "10000");

        Presupuesto v1 = presupuestoAprobado(orden, base);
        assertThat(v1.getNeto()).isEqualByComparingTo("40000");
        assertThat(v1.getImpuesto()).isEqualByComparingTo("7600");
        assertThat(v1.getTotal()).isEqualByComparingTo("47600");

        como("recepcion");
        Presupuesto v2 = presupuestoService.crearVersion(orden.getId());
        presupuestoService.agregarServicio(v2.getId(), adicional.getId(), BigDecimal.ONE);
        assertThat(v2.getNeto()).isEqualByComparingTo("50000");
        assertThat(v2.getImpuesto()).isEqualByComparingTo("9500");
        assertThat(v2.getTotal()).isEqualByComparingTo("59500");
        assertThat(saldoService.totalAprobado(orden.getId())).isEqualByComparingTo("47600");

        como("admin");
        presupuestoService.autorizar(v2.getId());
        SecurityContextHolder.clearContext();
        presupuestoService.registrarDecisionCliente(orden.getId(), v2.getId(), true);
        assertThat(saldoService.totalAprobado(orden.getId())).isEqualByComparingTo("59500");
    }

    @Test
    void cp06PrecioCotizadoNoCambiaConElCatalogo() {
        Orden orden = ordenNueva();
        Servicio s = servicio("Servicio CP06", "40000");
        Presupuesto p = presupuestoAprobado(orden, s);

        como("admin");
        ServicioForm cambio = ServicioForm.desde(s);
        cambio.setTarifa(new BigDecimal("55000"));
        servicioService.actualizar(s.getId(), cambio);

        assertThat(p.getDetalles().get(0).getPrecioUnitario()).isEqualByComparingTo("40000");
        assertThat(p.getTotal()).isEqualByComparingTo("47600");
    }

    @Test
    void cp09CondicionesDeAvance() {
        Orden orden = ordenNueva();
        como("recepcion");
        ordenService.cambiarEstado(orden.getId(), EstadoOrden.EN_DIAGNOSTICO, null);
        assertThatThrownBy(() -> ordenService.cambiarEstado(orden.getId(), EstadoOrden.EN_REPARACION, null))
                .isInstanceOf(ReglaNegocioException.class);

        presupuestoAprobado(orden, servicio("Servicio CP09", "40000"));
        como("mecanico1");
        ordenService.cambiarEstado(orden.getId(), EstadoOrden.EN_REPARACION, null);
        assertThatThrownBy(() -> ordenService.cambiarEstado(orden.getId(), EstadoOrden.LISTA, null))
                .isInstanceOf(ReglaNegocioException.class);
        ordenService.registrarControl(orden.getId(), true, null);
        ordenService.cambiarEstado(orden.getId(), EstadoOrden.LISTA, null);

        como("recepcion");
        assertThatThrownBy(() -> ordenService.cambiarEstado(orden.getId(), EstadoOrden.ENTREGADA, null))
                .isInstanceOf(ReglaNegocioException.class);
        pagoService.registrar(orden.getId(), new BigDecimal("47600"), MetodoPago.EFECTIVO, null);
        ordenService.cambiarEstado(orden.getId(), EstadoOrden.ENTREGADA, null);
        assertThat(ordenService.obtener(orden.getId()).getFechaEntrega()).isNotNull();
    }

    @Test
    void cp08MecanicoNoAsignadoNoOperaLaOrden() {
        Orden orden = ordenNueva();
        como("mecanico2");
        assertThatThrownBy(() -> ordenService.obtener(orden.getId())).isInstanceOf(AccessDeniedException.class);
        assertThatThrownBy(() -> presupuestoService.registrarDiagnostico(orden.getId(), "Pastillas gastadas"))
                .isInstanceOf(AccessDeniedException.class);
        como("mecanico1");
        assertThat(presupuestoService.registrarDiagnostico(orden.getId(), "Pastillas gastadas").getId()).isNotNull();
    }

    @Test
    void cp20Cp21Cp22PagosSaldosYAnulacion() {
        Orden orden = ordenNueva();
        presupuestoAprobado(orden, servicio("Servicio CP20", "40000"));

        como("recepcion");
        Pago abono = pagoService.registrar(orden.getId(), new BigDecimal("10000"), MetodoPago.TRANSFERENCIA, "op-1");
        assertThat(saldoService.saldo(orden.getId())).isEqualByComparingTo("37600");

        for (String invalido : new String[]{"0", "-5000", "37601"}) {
            assertThatThrownBy(() -> pagoService.registrar(orden.getId(), new BigDecimal(invalido), MetodoPago.EFECTIVO, null))
                    .isInstanceOf(ReglaNegocioException.class);
        }
        assertThat(saldoService.saldo(orden.getId())).isEqualByComparingTo("37600");

        pagoService.registrar(orden.getId(), new BigDecimal("37600"), MetodoPago.EFECTIVO, null);
        assertThat(saldoService.saldo(orden.getId())).isEqualByComparingTo("0");

        assertThatThrownBy(() -> pagoService.anular(abono.getId(), "Error de digitación"))
                .isInstanceOf(AccessDeniedException.class);
        como("admin");
        pagoService.anular(abono.getId(), "Error de digitación");
        assertThat(saldoService.saldo(orden.getId())).isEqualByComparingTo("10000");
        assertThat(pagoService.obtener(abono.getId()).getAnuladoPor()).isEqualTo("admin");
    }

    @Test
    void cp14Cp15MovimientosDeInventario() {
        Orden orden = ordenNueva();
        como("admin");
        RepuestoForm form = new RepuestoForm();
        form.setCodigo("CP14-" + SECUENCIA.incrementAndGet());
        form.setNombre("Repuesto de prueba");
        form.setStockMinimo(8);
        form.setPrecioVenta(new BigDecimal("5000"));
        Long id = inventarioService.crear(form).getId();
        inventarioService.registrarEntrada(id, 10, "Carga inicial");

        como("recepcion");
        inventarioService.registrarConsumo(id, orden.getId(), 3, null);
        assertThat(inventarioService.obtener(id).getStock()).isEqualTo(7);
        assertThat(inventarioService.obtener(id).isBajoMinimo()).isTrue();

        assertThatThrownBy(() -> inventarioService.registrarConsumo(id, orden.getId(), 8, null))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> inventarioService.registrarConsumo(id, orden.getId(), 0, null))
                .isInstanceOf(ReglaNegocioException.class);
        assertThat(inventarioService.obtener(id).getStock()).isEqualTo(7);

        como("mecanico1");
        assertThatThrownBy(() -> inventarioService.registrarConsumo(id, orden.getId(), 1, null))
                .isInstanceOf(AccessDeniedException.class);

        como("admin");
        MovimientoInventario consumo = inventarioService.consumosOrden(orden.getId()).get(0);
        inventarioService.revertirConsumo(consumo.getId(), "Repuesto no utilizado");
        assertThat(inventarioService.obtener(id).getStock()).isEqualTo(10);
    }

    @Test
    void cp17Cp18EnlacePrivadoVigenteYRevocado() {
        Orden orden = ordenNueva();
        como("recepcion");
        assertThatThrownBy(() -> enlaceService.emitir(orden.getId(), 7)).isInstanceOf(AccessDeniedException.class);
        assertThat(enlaceService.enlaceVigente(orden.getId())).isEmpty();

        como("admin");
        String token = enlaceService.emitir(orden.getId(), 7);
        assertThat(enlaceService.resolver(token).getId()).isEqualTo(orden.getId());
        assertThatThrownBy(() -> enlaceService.resolver(token + "x")).isInstanceOf(RecursoNoEncontradoException.class);

        como("recepcion");
        assertThat(enlaceService.enlaceVigente(orden.getId()).orElseThrow().url()).endsWith("/seguimiento/" + token);
        como("mecanico1");
        assertThatThrownBy(() -> enlaceService.enlaceVigente(orden.getId())).isInstanceOf(AccessDeniedException.class);

        como("admin");
        String nuevo = enlaceService.emitir(orden.getId(), 7);
        assertThatThrownBy(() -> enlaceService.resolver(token)).isInstanceOf(RecursoNoEncontradoException.class);
        assertThat(enlaceService.resolver(nuevo).getId()).isEqualTo(orden.getId());

        Long enlaceId = enlaceService.enlacesDeOrden(orden.getId()).get(0).getId();
        enlaceService.revocar(enlaceId);
        assertThatThrownBy(() -> enlaceService.resolver(nuevo)).isInstanceOf(RecursoNoEncontradoException.class);
        como("recepcion");
        assertThat(enlaceService.enlaceVigente(orden.getId())).isEmpty();
    }

    @Test
    void cp13DecisionDelClienteNoSeDuplica() {
        Orden orden = ordenNueva();
        Presupuesto p = presupuestoAprobado(orden, servicio("Servicio CP13", "40000"));
        assertThatThrownBy(() -> presupuestoService.registrarDecisionCliente(orden.getId(), p.getId(), false))
                .isInstanceOf(ReglaNegocioException.class);
        assertThatThrownBy(() -> presupuestoService.registrarDecisionCliente(orden.getId() + 999, p.getId(), true))
                .isInstanceOf(RecursoNoEncontradoException.class);
    }

    @Test
    void cp24IndicadoresSoloParaAdministracionYExcluyenAnulados() {
        Orden orden = ordenNueva();
        presupuestoAprobado(orden, servicio("Servicio CP24", "40000"));
        como("recepcion");
        Pago anulado = pagoService.registrar(orden.getId(), new BigDecimal("5000"), MetodoPago.EFECTIVO, null);
        pagoService.registrar(orden.getId(), new BigDecimal("10000"), MetodoPago.EFECTIVO, null);
        LocalDate hoy = LocalDate.now();
        assertThatThrownBy(() -> indicadoresService.calcular(hoy, hoy)).isInstanceOf(AccessDeniedException.class);

        como("admin");
        BigDecimal antes = indicadoresService.calcular(hoy, hoy).cobros();
        pagoService.anular(anulado.getId(), "Prueba");
        BigDecimal despues = indicadoresService.calcular(hoy, hoy).cobros();
        assertThat(antes.subtract(despues)).isEqualByComparingTo("5000");
    }

    @Test
    void cp23TotalesCobrosYDuracionDelPeriodo() {
        Orden abierta = ordenNueva();
        presupuestoAprobado(abierta, servicio("Servicio CP23 uno", "40000"));
        Orden entregada = ordenNueva();
        presupuestoAprobado(entregada, servicio("Servicio CP23 dos", "20000"));

        como("recepcion");
        pagoService.registrar(abierta.getId(), new BigDecimal("10000"), MetodoPago.EFECTIVO, null);
        Pago anulado = pagoService.registrar(abierta.getId(), new BigDecimal("5000"), MetodoPago.EFECTIVO, null);
        pagoService.registrar(entregada.getId(), new BigDecimal("23800"), MetodoPago.EFECTIVO, null);
        como("admin");
        pagoService.anular(anulado.getId(), "Prueba CP23");

        entregar(entregada.getId());
        Orden guardada = ordenRepository.findById(entregada.getId()).orElseThrow();
        guardada.setFechaIngreso(guardada.getFechaEntrega().minusHours(4));
        ordenRepository.saveAndFlush(guardada);

        como("admin");
        LocalDate hoy = LocalDate.now();
        Indicadores ind = indicadoresService.calcular(hoy.minusDays(1), hoy);
        assertThat(ind.cobros()).isEqualByComparingTo("33800");
        assertThat(ind.saldoPendiente()).isEqualByComparingTo("37600");
        assertThat(ind.ordenesEntregadas()).isEqualTo(1);
        assertThat(ind.promedioHorasAtencion()).isEqualByComparingTo("4.0");
    }

    @Test
    void cp25ServiciosSoloDeLaUltimaVersionAprobada() {
        Servicio a = servicio("Servicio A CP25", "10000");
        Servicio b = servicio("Servicio B CP25", "8000");

        Orden primera = ordenNueva();
        presupuestoAprobado(primera, a);
        como("recepcion");
        Presupuesto v2 = presupuestoService.crearVersion(primera.getId());
        presupuestoService.agregarServicio(v2.getId(), a.getId(), BigDecimal.ONE);
        presupuestoService.agregarServicio(v2.getId(), b.getId(), BigDecimal.ONE);
        aprobarComoCliente(primera, v2);
        como("recepcion");
        Presupuesto v3 = presupuestoService.crearVersion(primera.getId());
        presupuestoService.agregarServicio(v3.getId(), a.getId(), new BigDecimal("5"));
        como("admin");
        presupuestoService.autorizar(v3.getId());
        SecurityContextHolder.clearContext();
        presupuestoService.registrarDecisionCliente(primera.getId(), v3.getId(), false);

        Orden segunda = ordenNueva();
        presupuestoAprobado(segunda, a);

        como("admin");
        LocalDate hoy = LocalDate.now();
        List<ServicioFrecuencia> servicios = indicadoresService.calcular(hoy.minusDays(1), hoy).servicios();
        assertThat(servicios).hasSize(2);
        assertThat(servicios.get(0).servicio()).isEqualTo("Servicio A CP25");
        assertThat(servicios.get(0).cantidad()).isEqualByComparingTo("3");
        assertThat(servicios.get(1).servicio()).isEqualTo("Servicio B CP25");
        assertThat(servicios.get(1).cantidad()).isEqualByComparingTo("1");
    }

    private void entregar(Long ordenId) {
        como("recepcion");
        ordenService.cambiarEstado(ordenId, EstadoOrden.EN_DIAGNOSTICO, null);
        como("mecanico1");
        ordenService.cambiarEstado(ordenId, EstadoOrden.EN_REPARACION, null);
        ordenService.registrarControl(ordenId, true, null);
        ordenService.cambiarEstado(ordenId, EstadoOrden.LISTA, null);
        como("recepcion");
        ordenService.cambiarEstado(ordenId, EstadoOrden.ENTREGADA, null);
    }

    private void aprobarComoCliente(Orden orden, Presupuesto p) {
        como("admin");
        presupuestoService.autorizar(p.getId());
        SecurityContextHolder.clearContext();
        presupuestoService.registrarDecisionCliente(orden.getId(), p.getId(), true);
    }

    private Orden ordenNueva() {
        como("recepcion");
        int n = SECUENCIA.incrementAndGet();
        ClienteForm cliente = new ClienteForm();
        cliente.setTipo(TipoCliente.PERSONA);
        cliente.setRut(Rut.conDigitoVerificador(30000000 + n));
        cliente.setNombre("Cliente de prueba " + n);
        Long clienteId = clienteService.crear(cliente).getId();

        VehiculoForm vehiculo = new VehiculoForm();
        vehiculo.setPatente(String.format("TT%04d", n));
        vehiculo.setMarca("Marca");
        vehiculo.setModelo("Modelo");
        Vehiculo v = clienteService.crearVehiculo(clienteId, vehiculo);

        OrdenForm form = new OrdenForm();
        form.setVehiculoId(v.getId());
        form.setMotivo("Prueba automatizada");
        form.setKilometraje(1000);
        form.setCombustible(Combustible.MEDIO);
        form.setMecanicoId(usuarios.findByUsername("mecanico1").orElseThrow().getId());
        return ordenService.crear(form);
    }

    private Servicio servicio(String nombre, String tarifa) {
        como("admin");
        ServicioForm form = new ServicioForm();
        form.setNombre(nombre);
        form.setModalidad(Modalidad.FIJO);
        form.setTarifa(new BigDecimal(tarifa));
        return servicioService.crear(form);
    }

    private Presupuesto presupuestoAprobado(Orden orden, Servicio servicio) {
        como("recepcion");
        Presupuesto p = presupuestoService.crearVersion(orden.getId());
        presupuestoService.agregarServicio(p.getId(), servicio.getId(), BigDecimal.ONE);
        como("admin");
        presupuestoService.autorizar(p.getId());
        SecurityContextHolder.clearContext();
        presupuestoService.registrarDecisionCliente(orden.getId(), p.getId(), true);
        return p;
    }

    private void como(String username) {
        UserDetails usuario = userDetailsService.loadUserByUsername(username);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(usuario, null, usuario.getAuthorities()));
    }
}
