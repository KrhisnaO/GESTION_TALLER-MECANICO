package cl.duoc.taller.service;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Repuesto;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.MovimientoInventarioRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.RepuestoRepository;
import cl.duoc.taller.security.UsuarioActual;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class InventarioServiceTest {

    @Mock
    private RepuestoRepository repuestos;
    @Mock
    private MovimientoInventarioRepository movimientos;
    @Mock
    private OrdenRepository ordenes;
    @Mock
    private UsuarioActual usuarioActual;
    @Mock
    private AuditoriaService auditoria;

    @InjectMocks
    private InventarioService service;

    @Test
    void consumoSinStockSuficienteNoRegistraMovimiento() {
        Repuesto filtro = mock(Repuesto.class);
        when(filtro.isActivo()).thenReturn(true);
        when(filtro.getNombre()).thenReturn("Filtro de aceite");
        Orden orden = mock(Orden.class);
        when(orden.isAbierta()).thenReturn(true);
        when(repuestos.findById(1L)).thenReturn(Optional.of(filtro));
        when(ordenes.findById(2L)).thenReturn(Optional.of(orden));
        when(repuestos.descontar(1L, 3)).thenReturn(0);

        assertThatThrownBy(() -> service.registrarConsumo(1L, 2L, 3, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("Stock insuficiente");
        verify(movimientos, never()).save(any());
    }

    @Test
    void noConsumeEnOrdenEntregada() {
        Repuesto filtro = mock(Repuesto.class);
        when(filtro.isActivo()).thenReturn(true);
        Orden entregada = mock(Orden.class);
        when(entregada.isAbierta()).thenReturn(false);
        when(repuestos.findById(1L)).thenReturn(Optional.of(filtro));
        when(ordenes.findById(2L)).thenReturn(Optional.of(entregada));

        assertThatThrownBy(() -> service.registrarConsumo(1L, 2L, 1, null))
                .isInstanceOf(ReglaNegocioException.class)
                .hasMessageContaining("entregada");
        verify(repuestos, never()).descontar(anyLong(), anyInt());
    }
}
