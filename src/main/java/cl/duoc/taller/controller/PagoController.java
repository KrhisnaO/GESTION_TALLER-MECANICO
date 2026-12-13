package cl.duoc.taller.controller;

import cl.duoc.taller.entity.Pago;
import cl.duoc.taller.enums.MetodoPago;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.service.ComprobantePdf;
import cl.duoc.taller.service.PagoService;
import java.math.BigDecimal;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PagoController {

    private final PagoService service;
    private final ComprobantePdf comprobantePdf;

    public PagoController(PagoService service, ComprobantePdf comprobantePdf) {
        this.service = service;
        this.comprobantePdf = comprobantePdf;
    }

    @PostMapping("/ordenes/{ordenId}/pagos")
    public String registrar(@PathVariable Long ordenId, @RequestParam(required = false) String monto,
                            @RequestParam(required = false) MetodoPago metodo,
                            @RequestParam(required = false) String referencia, RedirectAttributes flash) {
        try {
            Pago pago = service.registrar(ordenId, leerMonto(monto), metodo, referencia);
            flash.addFlashAttribute("exito", "Pago registrado. Comprobante " + pago.getNumeroComprobante());
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + ordenId + "#pagos";
    }

    @PostMapping("/pagos/{pagoId}/anular")
    public String anular(@PathVariable Long pagoId, @RequestParam(required = false) String motivo,
                         RedirectAttributes flash) {
        Long ordenId = service.obtener(pagoId).getOrden().getId();
        try {
            service.anular(pagoId, motivo);
            flash.addFlashAttribute("exito", "Pago anulado");
        } catch (ReglaNegocioException e) {
            flash.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/ordenes/" + ordenId + "#pagos";
    }

    @GetMapping("/pagos/{pagoId}/comprobante")
    public ResponseEntity<byte[]> comprobante(@PathVariable Long pagoId) {
        Pago pago = service.obtener(pagoId);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        ContentDisposition.inline().filename(pago.getNumeroComprobante() + ".pdf").build().toString())
                .body(comprobantePdf.generar(pago));
    }

    private static BigDecimal leerMonto(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        String limpio = texto.replace("$", "").replace(".", "").replace(" ", "").trim();
        try {
            return new BigDecimal(limpio.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new ReglaNegocioException("Monto no válido");
        }
    }
}
