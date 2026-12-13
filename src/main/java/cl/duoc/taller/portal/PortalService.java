package cl.duoc.taller.portal;

import cl.duoc.taller.comun.AlmacenArchivos;
import cl.duoc.taller.comun.RecursoNoEncontradoException;
import cl.duoc.taller.comun.ReglaNegocioException;
import cl.duoc.taller.ordenes.ArchivoOrden;
import cl.duoc.taller.ordenes.ArchivoOrdenRepository;
import cl.duoc.taller.ordenes.NotaOrdenRepository;
import cl.duoc.taller.ordenes.Orden;
import cl.duoc.taller.pagos.Pago;
import cl.duoc.taller.pagos.PagoRepository;
import cl.duoc.taller.pagos.SaldoService;
import cl.duoc.taller.presupuestos.EstadoPresupuesto;
import cl.duoc.taller.presupuestos.Presupuesto;
import cl.duoc.taller.presupuestos.PresupuestoPdf;
import cl.duoc.taller.presupuestos.PresupuestoRepository;
import cl.duoc.taller.presupuestos.PresupuestoService;
import java.util.EnumSet;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class PortalService {

    private static final EnumSet<EstadoPresupuesto> VISIBLES =
            EnumSet.of(EstadoPresupuesto.AUTORIZADO, EstadoPresupuesto.APROBADO, EstadoPresupuesto.RECHAZADO);

    private final EnlaceService enlaces;
    private final NotaOrdenRepository notas;
    private final ArchivoOrdenRepository archivos;
    private final PresupuestoRepository presupuestos;
    private final PresupuestoService presupuestoService;
    private final PresupuestoPdf presupuestoPdf;
    private final PagoRepository pagos;
    private final SaldoService saldoService;
    private final AlmacenArchivos almacen;

    public PortalService(EnlaceService enlaces, NotaOrdenRepository notas, ArchivoOrdenRepository archivos,
                         PresupuestoRepository presupuestos, PresupuestoService presupuestoService,
                         PresupuestoPdf presupuestoPdf, PagoRepository pagos, SaldoService saldoService,
                         AlmacenArchivos almacen) {
        this.enlaces = enlaces;
        this.notas = notas;
        this.archivos = archivos;
        this.presupuestos = presupuestos;
        this.presupuestoService = presupuestoService;
        this.presupuestoPdf = presupuestoPdf;
        this.pagos = pagos;
        this.saldoService = saldoService;
        this.almacen = almacen;
    }

    public ResumenCliente resumen(String token) {
        Orden orden = enlaces.resolver(token);
        Long id = orden.getId();
        List<Pago> pagosValidos = pagos.findByOrdenIdOrderByFechaPagoAsc(id).stream()
                .filter(p -> !p.isAnulado())
                .toList();
        return new ResumenCliente(
                orden,
                notas.findByOrdenIdAndPublicadaTrueOrderByFechaPublicacionAsc(id),
                archivos.findByOrdenIdAndPublicadoTrueOrderByFechaPublicacionAsc(id),
                presupuestos.findByOrdenIdAndEstadoInOrderByNumeroVersionDesc(id, VISIBLES),
                pagosValidos,
                saldoService.totalAprobado(id),
                saldoService.totalPagado(id),
                saldoService.saldo(id));
    }

    @Transactional
    public void decidir(String token, Long presupuestoId, boolean aprobado, boolean confirmado) {
        Orden orden = enlaces.resolver(token);
        if (!confirmado) {
            throw new ReglaNegocioException("Debe confirmar que revisó el presupuesto completo");
        }
        presupuestoService.registrarDecisionCliente(orden.getId(), presupuestoId, aprobado);
    }

    public ArchivoOrden archivo(String token, Long archivoId) {
        Orden orden = enlaces.resolver(token);
        return archivos.findById(archivoId)
                .filter(a -> a.isPublicado() && a.getOrden().getId().equals(orden.getId()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Archivo no encontrado"));
    }

    public byte[] contenidoArchivo(ArchivoOrden archivo) {
        return almacen.leer(archivo.getNombreAlmacenado());
    }

    public byte[] pdfPresupuesto(String token, Long presupuestoId) {
        Orden orden = enlaces.resolver(token);
        Presupuesto p = presupuestos.findById(presupuestoId)
                .filter(x -> x.getOrden().getId().equals(orden.getId()) && VISIBLES.contains(x.getEstado()))
                .orElseThrow(() -> new RecursoNoEncontradoException("Presupuesto no encontrado"));
        return presupuestoPdf.generar(p);
    }
}
