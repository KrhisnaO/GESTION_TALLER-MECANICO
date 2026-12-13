package cl.duoc.taller.indicadores;

import cl.duoc.taller.comun.ReglaNegocioException;
import cl.duoc.taller.ordenes.EstadoOrden;
import cl.duoc.taller.ordenes.Orden;
import cl.duoc.taller.ordenes.OrdenRepository;
import cl.duoc.taller.pagos.PagoRepository;
import cl.duoc.taller.pagos.SaldoService;
import cl.duoc.taller.presupuestos.DetallePresupuesto;
import cl.duoc.taller.presupuestos.Presupuesto;
import cl.duoc.taller.presupuestos.TipoDetalle;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class IndicadoresService {

    private final OrdenRepository ordenes;
    private final PagoRepository pagos;
    private final SaldoService saldoService;

    public IndicadoresService(OrdenRepository ordenes, PagoRepository pagos, SaldoService saldoService) {
        this.ordenes = ordenes;
        this.pagos = pagos;
        this.saldoService = saldoService;
    }

    public Indicadores calcular(LocalDate desde, LocalDate hasta) {
        if (desde == null || hasta == null || hasta.isBefore(desde)) {
            throw new ReglaNegocioException("Indique un período válido");
        }
        LocalDateTime inicio = desde.atStartOfDay();
        LocalDateTime fin = hasta.plusDays(1).atStartOfDay();

        BigDecimal cobros = pagos.totalValidoEntre(inicio, fin);
        long cantidadPagos = pagos.cantidadValidaEntre(inicio, fin);

        List<Orden> recibidas = ordenes.ingresadasEntre(inicio, fin);
        BigDecimal saldoPendiente = BigDecimal.ZERO;
        Map<String, BigDecimal> cantidades = new HashMap<>();
        Map<String, Long> ordenesPorServicio = new HashMap<>();
        for (Orden orden : recibidas) {
            saldoPendiente = saldoPendiente.add(saldoService.saldo(orden.getId()));
            Optional<Presupuesto> vigente = saldoService.presupuestoVigente(orden.getId());
            vigente.ifPresent(p -> acumularServicios(p, cantidades, ordenesPorServicio));
        }

        List<ServicioFrecuencia> servicios = cantidades.entrySet().stream()
                .map(e -> new ServicioFrecuencia(e.getKey(), e.getValue(), ordenesPorServicio.get(e.getKey())))
                .sorted(Comparator.comparing(ServicioFrecuencia::cantidad).reversed()
                        .thenComparing(ServicioFrecuencia::servicio))
                .toList();

        List<Orden> entregadas = recibidas.stream()
                .filter(o -> o.getEstado() == EstadoOrden.ENTREGADA && o.getFechaEntrega() != null)
                .toList();

        return new Indicadores(desde, hasta, cobros, cantidadPagos, recibidas.size(), entregadas.size(),
                saldoPendiente, servicios, promedioHoras(entregadas));
    }

    private static void acumularServicios(Presupuesto p, Map<String, BigDecimal> cantidades,
                                          Map<String, Long> ordenesPorServicio) {
        Map<String, BigDecimal> porOrden = new HashMap<>();
        for (DetallePresupuesto d : p.getDetalles()) {
            if (d.getTipo() == TipoDetalle.SERVICIO) {
                porOrden.merge(d.getDescripcion(), d.getCantidad(), BigDecimal::add);
            }
        }
        porOrden.forEach((servicio, cantidad) -> {
            cantidades.merge(servicio, cantidad, BigDecimal::add);
            ordenesPorServicio.merge(servicio, 1L, Long::sum);
        });
    }

    private static BigDecimal promedioHoras(List<Orden> entregadas) {
        if (entregadas.isEmpty()) {
            return null;
        }
        long minutos = entregadas.stream()
                .mapToLong(o -> Duration.between(o.getFechaIngreso(), o.getFechaEntrega()).toMinutes())
                .sum();
        return BigDecimal.valueOf(minutos)
                .divide(BigDecimal.valueOf(60L * entregadas.size()), 1, RoundingMode.HALF_UP);
    }
}
