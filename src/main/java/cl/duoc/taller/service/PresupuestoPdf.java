package cl.duoc.taller.service;

import cl.duoc.taller.entity.DetallePresupuesto;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.entity.Presupuesto;
import cl.duoc.taller.util.DocumentoPdf;
import cl.duoc.taller.util.Formato;
import java.math.BigDecimal;
import org.springframework.stereotype.Component;

@Component
public class PresupuestoPdf {

    private static final float[] ANCHOS = {250, 70, 90, 102};
    private static final boolean[] DERECHA = {false, true, true, true};

    public byte[] generar(Presupuesto p) {
        Orden orden = p.getOrden();
        try (DocumentoPdf pdf = new DocumentoPdf()) {
            pdf.titulo("Presupuesto " + orden.getCodigo() + " - Versión " + p.getNumeroVersion());
            pdf.linea("Estado: " + p.getEstado().getEtiqueta());
            pdf.linea("Fecha de emisión: " + Formato.fechaHora(p.getFechaAutorizacion() != null ? p.getFechaAutorizacion() : p.getFechaCreacion()));
            pdf.linea("Cliente: " + orden.getVehiculo().getCliente().getNombre() + "  RUT " + orden.getVehiculo().getCliente().getRut());
            pdf.linea("Vehículo: " + orden.getVehiculo().getDescripcion());
            pdf.espacio();
            pdf.fila(new String[]{"Detalle", "Cantidad", "Precio unit.", "Subtotal"}, ANCHOS, DERECHA, true);
            pdf.separador();
            for (DetallePresupuesto d : p.getDetalles()) {
                pdf.fila(new String[]{
                        d.getTipo().getEtiqueta() + ": " + d.getDescripcion(),
                        Formato.cantidad(d.getCantidad()),
                        Formato.pesos(d.getPrecioUnitario()),
                        Formato.pesos(d.getSubtotal())}, ANCHOS, DERECHA, false);
            }
            pdf.separador();
            totales(pdf, "Neto", p.getNeto(), false);
            totales(pdf, "IVA " + p.getTasaImpuesto().movePointRight(2).stripTrailingZeros().toPlainString() + "%", p.getImpuesto(), false);
            totales(pdf, "Total", p.getTotal(), true);
            pdf.espacio();
            pdf.parrafo("Documento informativo. No constituye boleta ni factura.");
            return pdf.generar();
        }
    }

    private void totales(DocumentoPdf pdf, String etiqueta, BigDecimal monto, boolean negrita) {
        pdf.fila(new String[]{"", "", etiqueta, Formato.pesos(monto)}, ANCHOS, DERECHA, negrita);
    }
}
