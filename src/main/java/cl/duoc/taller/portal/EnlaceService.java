package cl.duoc.taller.portal;

import cl.duoc.taller.comun.AuditoriaService;
import cl.duoc.taller.comun.RecursoNoEncontradoException;
import cl.duoc.taller.comun.ReglaNegocioException;
import cl.duoc.taller.ordenes.Orden;
import cl.duoc.taller.ordenes.OrdenRepository;
import cl.duoc.taller.seguridad.UsuarioActual;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.HexFormat;
import java.util.List;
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
    private final int diasVigencia;

    public EnlaceService(EnlaceClienteRepository enlaces, OrdenRepository ordenes, UsuarioActual usuarioActual,
                         AuditoriaService auditoria, @Value("${taller.enlace.dias-vigencia}") int diasVigencia) {
        this.enlaces = enlaces;
        this.ordenes = ordenes;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
        this.diasVigencia = diasVigencia;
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
        byte[] bytes = new byte[32];
        ALEATORIO.nextBytes(bytes);
        String token = Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
        EnlaceCliente enlace = enlaces.save(new EnlaceCliente(orden, hash(token),
                LocalDateTime.now().plusDays(vigencia), usuarioActual.obtener().getUsername()));
        auditoria.registrar("EMITIR_ENLACE", "ORDEN", orden.getId(), "Enlace " + enlace.getId() + " vence " + enlace.getVence());
        return token;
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

    static String hash(String token) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            return HexFormat.of().formatHex(digest.digest(token.getBytes(StandardCharsets.UTF_8)));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException(e);
        }
    }
}
