// HU-01 | PASO 1 | CAPA: ENTRADA
// Puerta del microservicio: define la URL y a quién se le entrega la petición.
package co.com.crediya.api;

import co.com.crediya.api.dto.ErrorResponse;
import co.com.crediya.api.dto.RegistrarUsuarioRequest;
import co.com.crediya.api.dto.UsuarioResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import org.springdoc.core.annotations.RouterOperation;
import org.springdoc.core.annotations.RouterOperations;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.bind.annotation.RequestMethod;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * Rutas del microservicio AUTENTICACION (estilo funcional de WebFlux).
 */
@Configuration
public class RouterRest {

    // URL del endpoint que pide la HU-01
    static final String PATH_USUARIOS = "/api/v1/usuarios";

    @Bean
    // Todo este bloque es SOLO documentación para Swagger, no es lógica
    @RouterOperations({
            @RouterOperation(path = PATH_USUARIOS, method = RequestMethod.POST,
                    beanClass = UsuarioHandler.class, beanMethod = "registrarUsuario",
                    operation = @Operation(operationId = "registrarUsuario", summary = "HU-01 Registrar usuario",
                            tags = "Usuarios",
                            requestBody = @RequestBody(required = true,
                                    content = @Content(schema = @Schema(implementation = RegistrarUsuarioRequest.class))),
                            responses = {
                                    @ApiResponse(responseCode = "201", description = "Usuario registrado",
                                            content = @Content(schema = @Schema(implementation = UsuarioResponse.class))),
                                    @ApiResponse(responseCode = "400", description = "Datos inválidos",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "409", description = "Correo ya registrado",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
                                    @ApiResponse(responseCode = "500", description = "Error interno controlado",
                                            content = @Content(schema = @Schema(implementation = ErrorResponse.class)))
                            }))
    })
    public RouterFunction<ServerResponse> routerFunction(UsuarioHandler usuarioHandler,
                                                         GlobalExceptionHandler exceptionHandler) {
        return RouterFunctions.route()
                // Cuando llega un POST a esa URL, lo atiende el método registrarUsuario (sigue en el PASO 3)
                .POST(PATH_USUARIOS, usuarioHandler::registrarUsuario)
                // Cualquier error de este flujo se envía al manejador global (PASO 13)
                .onError(Throwable.class, exceptionHandler::handle)
                .build();
    }
}
