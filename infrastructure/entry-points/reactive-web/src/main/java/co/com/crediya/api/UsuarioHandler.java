// HU-01 | PASO 3 | CAPA: ENTRADA
// Recibe la petición, llama al caso de uso y arma la respuesta. NO tiene reglas de negocio.
package co.com.crediya.api;

import co.com.crediya.api.dto.RegistrarUsuarioRequest;
import co.com.crediya.model.exceptions.ValidacionException;
import co.com.crediya.usecase.registrarusuario.RegistrarUsuarioUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;

/**
 * Adaptador de entrada: recibe la petición HTTP y la entrega al caso de uso.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class UsuarioHandler {

    // Spring inyecta el caso de uso por constructor (@RequiredArgsConstructor lo genera)
    private final RegistrarUsuarioUseCase registrarUsuarioUseCase;

    public Mono<ServerResponse> registrarUsuario(ServerRequest request) {
        // La traza es un id que permite seguir esta petición en los logs
        String traza = request.exchange().getRequest().getId();
        log.info("[traza={}] Petición recibida: POST /api/v1/usuarios", traza);

        // 3.1 Lee el JSON y lo convierte en DTO sin bloquear el hilo (Mono = 0 o 1 resultado)
        return request.bodyToMono(RegistrarUsuarioRequest.class)
                // 3.2 Si no enviaron body, error de validación (400)
                .switchIfEmpty(Mono.error(new ValidacionException(
                        List.of("El cuerpo de la petición es obligatorio"))))
                // 3.3 Convierte DTO -> User (PASO 4)
                .map(UsuarioMapper::toDomain)
                // 3.4 Entrega el User al caso de uso (PASO 6). flatMap porque devuelve otro Mono
                .flatMap(registrarUsuarioUseCase::registrar)
                .doOnNext(user -> log.info("[traza={}] Usuario registrado con id {}", traza, user.getId()))
                // 3.5 Si todo salió bien responde 201 Created, con header Location y el usuario en JSON
                .flatMap(user -> ServerResponse
                        .created(URI.create("/api/v1/usuarios/" + user.getId()))
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(UsuarioMapper.toResponse(user)));
    }
}
