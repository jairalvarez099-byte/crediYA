// HU-01 | PASO 13 | CAPA: ERRORES
// Convierte cualquier error en un JSON controlado. El cliente nunca ve un stacktrace.
package co.com.crediya.api;

import co.com.crediya.api.dto.ErrorResponse;
import co.com.crediya.model.exceptions.CorreoYaRegistradoException;
import co.com.crediya.model.exceptions.ValidacionException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.codec.DecodingException;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebInputException;
import reactor.core.publisher.Mono;

import java.time.Instant;
import java.util.List;

/**
 * Manejo centralizado de excepciones: convierte cualquier error en una respuesta JSON controlada.
 */
@Slf4j
@Component
public class GlobalExceptionHandler {

    static final String MENSAJE_ERROR_INTERNO = "Ocurrió un error inesperado, intente más tarde";

    public Mono<ServerResponse> handle(Throwable error, ServerRequest request) {
        String traza = request.exchange().getRequest().getId();

        return switch (error) {
            // Datos que no cumplen las reglas -> 400
            case ValidacionException e -> {
                log.warn("[traza={}] Validación fallida: {}", traza, e.getErrores());
                yield responder(HttpStatus.BAD_REQUEST, "VALIDACION", e.getMessage(), e.getErrores(), traza);
            }
            // Correo repetido -> 409 Conflict
            case CorreoYaRegistradoException e -> {
                log.warn("[traza={}] {}", traza, e.getMessage());
                yield responder(HttpStatus.CONFLICT, "CORREO_DUPLICADO", e.getMessage(), List.of(), traza);
            }
            // JSON mal formado o tipo incorrecto -> 400
            case ServerWebInputException e -> {
                log.warn("[traza={}] Cuerpo de petición inválido: {}", traza, e.getMostSpecificCause().getMessage());
                yield responder(HttpStatus.BAD_REQUEST, "FORMATO_INVALIDO",
                        "El cuerpo de la petición no tiene un formato válido (revise tipos y fechas yyyy-MM-dd)",
                        List.of(), traza);
            }
            // JSON que no se puede leer -> 400
            case DecodingException e -> {
                log.warn("[traza={}] JSON inválido: {}", traza, e.getMessage());
                yield responder(HttpStatus.BAD_REQUEST, "FORMATO_INVALIDO",
                        "El cuerpo de la petición no tiene un formato válido", List.of(), traza);
            }
            // Error inesperado -> 500 con mensaje genérico
            default -> {
                log.error("[traza={}] Error inesperado", traza, error);
                yield responder(HttpStatus.INTERNAL_SERVER_ERROR, "ERROR_INTERNO",
                        MENSAJE_ERROR_INTERNO, List.of(), traza);
            }
        };
    }

    private static Mono<ServerResponse> responder(HttpStatus status, String codigo, String mensaje,
                                                  List<String> errores, String traza) {
        ErrorResponse body = new ErrorResponse(status.value(), codigo, mensaje, errores, traza, Instant.now());
        return ServerResponse.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body);
    }
}
