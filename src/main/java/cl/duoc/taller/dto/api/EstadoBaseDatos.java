package cl.duoc.taller.dto.api;

import java.util.Map;

public record EstadoBaseDatos(String motor, String version, String usuario, Map<String, Long> registros) {
}
