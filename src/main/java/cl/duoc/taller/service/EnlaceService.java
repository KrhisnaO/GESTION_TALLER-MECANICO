package cl.duoc.taller.service;

import cl.duoc.taller.dto.EnlaceCompartible;
import cl.duoc.taller.entity.Cliente;
import cl.duoc.taller.entity.EnlaceCliente;
import cl.duoc.taller.entity.Orden;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import cl.duoc.taller.repository.EnlaceClienteRepository;
import cl.duoc.taller.repository.OrdenRepository;
import cl.duoc.taller.security.CifradoEnlaces;
import cl.duoc.taller.security.UsuarioActual;
import cl.duoc.taller.util.Formato;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
import java.util.Optional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class EnlaceService {

    private static final SecureRandom ALEATORIO = new SecureRandom();

    private final EnlaceClienteRepository enlaces;
    private final OrdenRepository ordenes;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;
    private final CifradoEnlaces cifrado;
    private final int diasVigencia;
    private final String urlBase;

    public EnlaceService(EnlaceClienteRepository enlaces, OrdenRepository ordenes, UsuarioActual usuarioActual,
                         AuditoriaService auditoria, CifradoEnlaces cifrado,
                         @Value("${taller.enlace.dias-vigencia}") int diasVigencia,
                         @Value("${taller.url-base}") String urlBase) {
        this.enlaces = enlaces;
        this.ordenes = ordenes;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
        this.cifrado = cifrado;
        this.diasVigencia = diasVigencia;
        this.urlBase = urlBase;
    }

    @PreAuthorize("hasRole('ADMIN')")
    public String emitir(Long ordenId, Integer dias) {
        Orden orden = ordenes.findById(ordenId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Orden no encontrada"));
        if (!orden.isAbierta()) {
            throw new ReglaNegocioException("La orden ya fue entregada");
        }
        int vigencia = dias == null ? diasVigencia : dias;
        if (vigencia < 1 || vigencia > 30) {
            throw new ReglaNegocioException("La vigencia debe estar entre 1 y 30 días");
        }
        String usuario = usuarioActual.obtener().getUsername();
        for (EnlaceCliente anterior : enlaces.findByOrdenIdAndRevocadoFalseOrderByFechaCreacionDesc(ordenId)) {
            anterior.revocar(usuario);
            auditoria.registrar("REVOCAR_ENLACE", "ORDEN", ordenId, "Enlace " + anterior.getId() + " reemplazado");
        }
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        EnlaceCliente enlace = enlaces.save(new EnlaceCliente(orden, hash(token), cifrado.cifrar(token),
                LocalDateTime.now().plusDays(vigencia), usuario));
        auditoria.registrar("EMITIR_ENLACE", "ORDEN", orden.getId(), "Enlace " + enlace.getId() + " vence " + enlace.getVence());
        return token;
    }

    @Transactional(readOnly = true)
    @PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
    public Optional<EnlaceCompartible> enlaceVigente(Long ordenId) {
        return enlaces.findByOrdenIdAndRevocadoFalseOrderByFechaCreacionDesc(ordenId).stream()
                .filter(e -> e.isVigente() && e.getTokenCifrado() != null)
                .findFirst()
                .map(this::compartible);
    }

    @PreAuthorize("hasRole('ADMIN')")
    public Long revocar(Long enlaceId) {
        EnlaceCliente enlace = enlaces.findById(enlaceId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Enlace no encontrado"));
        if (enlace.isRevocado()) {
            return enlace.getOrden().getId();
        }
        enlace.revocar(usuarioActual.obtener().getUsername());
        auditoria.registrar("REVOCAR_ENLACE", "ORDEN", enlace.getOrden().getId(), "Enlace " + enlace.getId());
        return enlace.getOrden().getId();
    }

    @Transactional(readOnly = true)
    public List<EnlaceCliente> enlacesDeOrden(Long ordenId) {
        return enlaces.findByOrdenIdOrderByFechaCreacionDesc(ordenId);
    }

    @Transactional(readOnly = true)
    public Orden resolver(String token) {
        if (token == null || token.length() < 20 || token.length() > 100) {
            throw new RecursoNoEncontradoException("Enlace no válido");
        }
        return enlaces.findByTokenHash(hash(token))
                .filter(EnlaceCliente::isVigente)
                .map(EnlaceCliente::getOrden)
                .orElseThrow(() -> new RecursoNoEncontradoException("Enlace no válido, vencido o revocado"));
    }

    private EnlaceCompartible compartible(EnlaceCliente enlace) {
        Orden orden = enlace.getOrden();
        Cliente cliente = orden.getVehiculo().getCliente();
        String url = urlBase + "/seguimiento/" + cifrado.descifrar(enlace.getTokenCifrado());
        String mensaje = "Hola " + cliente.getNombre() + ", puede revisar el avance de su vehículo "
                + orden.getVehiculo().getPatente() + " en el siguiente enlace: " + url
                + " . El enlace es personal y vence el " + Formato.fechaHora(enlace.getVence()) + ".";
        String telefono = telefonoWhatsapp(cliente.getTelefono());
        String whatsapp = "https://wa.me/" + (telefono == null ? "" : telefono) + "?text=" + codificar(mensaje);
        String correo = "mailto:" + (cliente.getEmail() == null ? "" : cliente.getEmail())
                + "?subject=" + codificar("Seguimiento de su vehículo " + orden.getVehiculo().getPatente())
                + "&body=" + codificar(mensaje);
        return new EnlaceCompartible(url, enlace.getVence(), whatsapp, correo);
    }

    private static String telefonoWhatsapp(String telefono) {
        if (telefono == null) {
            return null;
        }
        String digitos = telefono.replaceAll("\\D", "");
        if (digitos.length() == 9 && digitos.startsWith("9")) {
            return "56" + digitos;
        }
        return digitos.isEmpty() ? null : digitos;
    }

    private static String codificar(String texto) {
        return URLEncoder.encode(texto, StandardCharsets.UTF_8).replace("+", "%20");
    }

    public static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
