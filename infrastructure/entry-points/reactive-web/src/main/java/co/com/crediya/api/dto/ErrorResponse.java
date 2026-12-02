package co.com.crediya.api.dto;

import java.time.Instant;
import java.util.List;

/**
 * Formato único de error: el usuario de la API siempre recibe esta estructura,
 * nunca un stacktrace ni un mensaje técnico inesperado.
 */
public record ErrorResponse(
        int estado,
        String codigo,
        String mensaje,
        List<String> errores,
        String traza,
        Instant fecha
) {
}
