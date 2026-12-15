package cl.duoc.taller.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.entity.Usuario;
import cl.duoc.taller.enums.MetodoPago;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.security.UsuarioActual;
import java.math.BigDecimal;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.junit.jupiter.MockitoSettings;
import org.mockito.quality.Strictness;

@ExtendWith(MockitoExtension.class)
@MockitoSettings(strictness = Strictness.LENIENT)
class PagoServiceTest {

    private static final Long ORDEN_ID = 1L;

    @Mock
    private PagoRepository pagos;
    @Mock
    private OrdenRepository ordenes;
    @Mock
    private SaldoService saldoService;
    @Mock
    private UsuarioActual usuarioActual;
    @Mock
    private AuditoriaService auditoria;

    @InjectMocks
    private PagoService service;

    private final Orden orden = mock(Orden.class);

    @BeforeEach
    void preparar() {
        Usuario recepcion = mock(Usuario.class);
        when(recepcion.getUsername()).thenReturn("recepcion");
        when(usuarioActual.obtener()).thenReturn(recepcion);
        when(orden.getId()).thenReturn(ORDEN_ID);
        when(ordenes.bloquear(ORDEN_ID)).thenReturn(Optional.of(orden));
        when(saldoService.presupuestoVigente(ORDEN_ID)).thenReturn(Optional.of(mock(Presupuesto.class)));
        when(saldoService.saldo(ORDEN_ID)).thenReturn(new BigDecimal("100000"));
        when(pagos.save(any(Pago.class))).thenAnswer(invocacion -> invocacion.getArgument(0));
    }

    @Test
    void registraAbonoDentroDelSaldo() {
        service.registrar(ORDEN_ID, new BigDecimal("40000"), MetodoPago.EFECTIVO, null);

        verify(pagos).save(any(Pago.class));
        verify(auditoria).registrar(eq("REGISTRAR_PAGO"), eq("PAGO"), any(), anyString());
    }

    @Test
    void rechazaMontoMayorAlSaldo() {
        assertThatThrownBy(() -> service.registrar(ORDEN_ID, new BigDecimal("100001"), MetodoPago.EFECTIVO, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("supera el saldo");
        verify(pagos, never()).save(any());
    }

    @Test
    void rechazaPagoSinPresupuestoAprobado() {
        when(saldoService.presupuestoVigente(ORDEN_ID)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.registrar(ORDEN_ID, new BigDecimal("1000"), MetodoPago.EFECTIVO, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("presupuesto aprobado");
        verify(pagos, never()).save(any());
    }

    @Test
    void rechazaMontoConDecimales() {
        assertThatThrownBy(() -> service.registrar(ORDEN_ID, new BigDecimal("1500.5"), MetodoPago.EFECTIVO, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("sin decimales");
        verify(pagos, never()).save(any());
    }

    @Test
    void anulacionExigeMotivo() {
        assertThatThrownBy(() -> service.anular(5L, " "))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("motivo");
        verifyNoInteractions(pagos, auditoria);
    }

    @Test
    void noAnulaUnPagoYaAnulado() {
        Pago anulado = mock(Pago.class);
        when(anulado.isAnulado()).thenReturn(true);
        when(anulado.getOrden()).thenReturn(orden);
        when(pagos.findById(5L)).thenReturn(Optional.of(anulado));

        assertThatThrownBy(() -> service.anular(5L, "Error de digitación"))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("ya está anulado");
        verify(anulado, never()).anular(anyString(), anyString());
        verify(auditoria, never()).registrar(anyString(), anyString(), anyLong(), anyString());
    }
}
