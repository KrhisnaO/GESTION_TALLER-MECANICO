package cl.duoc.taller.dto;

import java.time.LocalDateTime;

public record EnlaceCompartible(String url, LocalDateTime vence, String whatsapp, String correo) {
}
