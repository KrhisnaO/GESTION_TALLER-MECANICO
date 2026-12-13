package cl.duoc.taller.service;

import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.util.DocumentoPdf;
import cl.duoc.taller.util.Formato;
import org.springframework.stereotype.Component;

@Component
public class ComprobantePdf {

    private final SaldoService saldoService;

    public ComprobantePdf(SaldoService saldoService) {
        this.saldoService = saldoService;
    }

    public byte[] generar(Pago pago) {
        Orden orden = pago.getOrden();
        try (DocumentoPdf pdf = new DocumentoPdf()) {
            pdf.titulo("Comprobante interno de pago " + pago.getNumeroComprobante());
            pdf.linea("Orden: " + orden.getCodigo());
            pdf.linea("Cliente: " + orden.getVehiculo().getCliente().getNombre() + "  RUT " + orden.getVehiculo().getCliente().getRut());
            pdf.linea("Vehículo: " + orden.getVehiculo().getDescripcion());
            pdf.separador();
            pdf.linea("Fecha de pago: " + Formato.fechaHora(pago.getFechaPago()));
            pdf.linea("Monto: " + Formato.pesos(pago.getMonto()));
            pdf.linea("Método: " + pago.getMetodo().getEtiqueta());
            if (pago.getReferencia() != null) {
                pdf.linea("Referencia: " + pago.getReferencia());
            }
            pdf.linea("Registrado por: " + pago.getAutor());
            if (pago.isAnulado()) {
                pdf.linea("ANULADO el " + Formato.fechaHora(pago.getFechaAnulacion()) + " por " + pago.getAnuladoPor());
                pdf.linea("Motivo: " + pago.getMotivoAnulacion());
            }
            pdf.separador();
            pdf.linea("Total aprobado: " + Formato.pesos(saldoService.totalAprobado(orden.getId())));
            pdf.linea("Total pagado: " + Formato.pesos(saldoService.totalPagado(orden.getId())));
            pdf.linea("Saldo actual: " + Formato.pesos(saldoService.saldo(orden.getId())));
            pdf.espacio();
            pdf.parrafo("Comprobante interno del taller. No constituye boleta ni factura.");
            return pdf.generar();
        }
    }
}
