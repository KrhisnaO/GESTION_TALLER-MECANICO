package cl.duoc.taller.service;

import cl.duoc.taller.dto.Indicadores;
import cl.duoc.taller.dto.ServicioFrecuencia;
import cl.duoc.taller.entity.DetallePresupuesto;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.enums.EstadoOrden;
import cl.duoc.taller.enums.EstadoPresupuesto;
import cl.duoc.taller.enums.TipoDetalle;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.repository.PagoRepository;
import cl.duoc.taller.repository.PresupuestoRepository;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
@PreAuthorize("hasRole('ADMIN')")
public class IndicadoresService {

    private static final int TAMANO_LOTE = 900;

    private final OrdenRepository ordenes;
    private final PagoRepository pagos;
    private final PresupuestoRepository presupuestos;

    public IndicadoresService(OrdenRepository ordenes, PagoRepository pagos, PresupuestoRepository presupuestos) {
        this.ordenes = ordenes;
        this.pagos = pagos;
        this.presupuestos = presupuestos;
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
        List<Long> ids = recibidas.stream().map(Orden::getId).toList();
        Map<Long, Presupuesto> vigentes = presupuestosVigentes(ids);
        Map<Long, BigDecimal> pagado = pagadoPorOrden(ids);

        BigDecimal saldoPendiente = BigDecimal.ZERO;
        Map<String, BigDecimal> cantidades = new HashMap<>();
        Map<String, Long> ordenesPorServicio = new HashMap<>();
        for (Long id : ids) {
            Presupuesto vigente = vigentes.get(id);
            BigDecimal aprobado = vigente == null ? BigDecimal.ZERO : vigente.getTotal();
            saldoPendiente = saldoPendiente.add(aprobado.subtract(pagado.getOrDefault(id, BigDecimal.ZERO)));
            if (vigente != null) {
                acumularServicios(vigente, cantidades, ordenesPorServicio);
            }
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

    private Map<Long, Presupuesto> presupuestosVigentes(List<Long> ids) {
        Map<Long, Presupuesto> vigentes = new HashMap<>();
        for (List<Long> lote : lotes(ids)) {
            for (Presupuesto p : presupuestos.findByOrdenIdInAndEstado(lote, EstadoPresupuesto.APROBADO)) {
                vigentes.merge(p.getOrden().getId(), p,
                        (actual, otro) -> otro.getNumeroVersion() > actual.getNumeroVersion() ? otro : actual);
            }
        }
        return vigentes;
    }

    private Map<Long, BigDecimal> pagadoPorOrden(List<Long> ids) {
        Map<Long, BigDecimal> pagado = new HashMap<>();
        for (List<Long> lote : lotes(ids)) {
            for (Object[] fila : pagos.sumasValidasPorOrden(lote)) {
                pagado.put((Long) fila[0], (BigDecimal) fila[1]);
            }
        }
        return pagado;
    }

    private static List<List<Long>> lotes(List<Long> ids) {
        List<List<Long>> lotes = new ArrayList<>();
        for (int i = 0; i < ids.size(); i += TAMANO_LOTE) {
            lotes.add(ids.subList(i, Math.min(i + TAMANO_LOTE, ids.size())));
        }
        return lotes;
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
