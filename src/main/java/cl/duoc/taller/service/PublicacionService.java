package cl.duoc.taller.service;

import cl.duoc.taller.entity.ArchivoOrden;
import cl.duoc.taller.entity.NotaOrden;
import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.repository.ArchivoOrdenRepository;
import cl.duoc.taller.repository.NotaOrdenRepository;
import cl.duoc.taller.security.UsuarioActual;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
@PreAuthorize("hasAnyRole('ADMIN', 'RECEPCION')")
public class PublicacionService {

    private final NotaOrdenRepository notas;
    private final ArchivoOrdenRepository archivos;
    private final UsuarioActual usuarioActual;
    private final AuditoriaService auditoria;

    public PublicacionService(NotaOrdenRepository notas, ArchivoOrdenRepository archivos,
                              UsuarioActual usuarioActual, AuditoriaService auditoria) {
        this.notas = notas;
        this.archivos = archivos;
        this.usuarioActual = usuarioActual;
        this.auditoria = auditoria;
    }

    public Long publicarNota(Long notaId, boolean publicar) {
        NotaOrden nota = notas.findById(notaId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Nota no encontrada"));
        if (publicar) {
            nota.publicar(usuarioActual.obtener().getUsername());
        } else {
            nota.retirar();
        }
        auditoria.registrar(publicar ? "PUBLICAR_NOTA" : "RETIRAR_NOTA", "ORDEN", nota.getOrden().getId(), "Nota " + nota.getId());
        return nota.getOrden().getId();
    }

    public Long publicarArchivo(Long archivoId, boolean publicar) {
        ArchivoOrden archivo = archivos.findById(archivoId)
                .orElseThrow(() -> new RecursoNoEncontradoException("Archivo no encontrado"));
        if (publicar) {
            archivo.publicar(usuarioActual.obtener().getUsername());
        } else {
            archivo.retirar();
        }
        auditoria.registrar(publicar ? "PUBLICAR_ARCHIVO" : "RETIRAR_ARCHIVO", "ORDEN", archivo.getOrden().getId(), "Archivo " + archivo.getId());
        return archivo.getOrden().getId();
    }
}
