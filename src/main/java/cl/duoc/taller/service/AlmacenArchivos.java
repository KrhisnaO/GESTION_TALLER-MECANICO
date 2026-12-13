package cl.duoc.taller.service;

import cl.duoc.taller.exception.RecursoNoEncontradoException;
import cl.duoc.taller.exception.ReglaNegocioException;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AlmacenArchivos {

    private final Path directorio;
    private final List<String> tiposPermitidos;
    private final long tamanoMaximo;

    public AlmacenArchivos(@Value("${taller.archivos.directorio}") String directorio,
                           @Value("${taller.archivos.tipos-permitidos}") String tiposPermitidos,
                           @Value("${taller.archivos.tamano-maximo}") long tamanoMaximo) throws IOException {
        this.directorio = Paths.get(directorio).toAbsolutePath().normalize();
        this.tiposPermitidos = Arrays.stream(tiposPermitidos.split(",")).map(String::trim).toList();
        this.tamanoMaximo = tamanoMaximo;
        Files.createDirectories(this.directorio);
    }

    public ArchivoGuardado guardar(MultipartFile archivo) {
        if (archivo == null || archivo.isEmpty()) {
            throw new ReglaNegocioException("Seleccione un archivo");
        }
        if (archivo.getSize() > tamanoMaximo) {
            throw new ReglaNegocioException("El archivo supera el tamaño máximo de " + (tamanoMaximo / 1024 / 1024) + " MB");
        }
        String tipo = detectarTipo(archivo);
        if (tipo == null || !tiposPermitidos.contains(tipo)) {
            throw new ReglaNegocioException("Tipo de archivo no permitido. Use imágenes JPG o PNG");
        }
        String extension = "image/png".equals(tipo) ? ".png" : ".jpg";
        String nombre = UUID.randomUUID() + extension;
        try (InputStream in = archivo.getInputStream()) {
            Files.copy(in, directorio.resolve(nombre), StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new IllegalStateException("No fue posible guardar el archivo", e);
        }
        String original = nombreSinRuta(archivo.getOriginalFilename(), nombre);
        if (original.length() > 200) {
            original = original.substring(original.length() - 200);
        }
        return new ArchivoGuardado(nombre, original, tipo, archivo.getSize());
    }

    public byte[] leer(String nombreAlmacenado) {
        Path ruta = directorio.resolve(nombreAlmacenado).normalize();
        if (!ruta.startsWith(directorio) || !Files.exists(ruta)) {
            throw new RecursoNoEncontradoException("Archivo no encontrado");
        }
        try {
            return Files.readAllBytes(ruta);
        } catch (IOException e) {
            throw new IllegalStateException("No fue posible leer el archivo", e);
        }
    }

    private static String nombreSinRuta(String nombreOriginal, String alternativo) {
        if (nombreOriginal == null || nombreOriginal.isBlank()) {
            return alternativo;
        }
        int separador = Math.max(nombreOriginal.lastIndexOf('/'), nombreOriginal.lastIndexOf('\\'));
        return nombreOriginal.substring(separador + 1);
    }

    private String detectarTipo(MultipartFile archivo) {
        byte[] cabecera = new byte[8];
        try (InputStream in = archivo.getInputStream()) {
            int leidos = in.readNBytes(cabecera, 0, cabecera.length);
            if (leidos >= 3 && (cabecera[0] & 0xFF) == 0xFF && (cabecera[1] & 0xFF) == 0xD8 && (cabecera[2] & 0xFF) == 0xFF) {
                return "image/jpeg";
            }
            if (leidos >= 8 && (cabecera[0] & 0xFF) == 0x89 && cabecera[1] == 'P' && cabecera[2] == 'N' && cabecera[3] == 'G') {
                return "image/png";
            }
            return null;
        } catch (IOException e) {
            return null;
        }
    }

    public record ArchivoGuardado(String nombreAlmacenado, String nombreOriginal, String tipoContenido, long tamano) {
    }
}
