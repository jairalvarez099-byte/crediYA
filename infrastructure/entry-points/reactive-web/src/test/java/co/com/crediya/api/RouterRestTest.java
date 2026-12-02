package co.com.crediya.api;

import co.com.crediya.model.exceptions.CorreoYaRegistradoException;
import co.com.crediya.model.exceptions.ValidacionException;
import co.com.crediya.model.user.User;
import co.com.crediya.usecase.registrarusuario.RegistrarUsuarioUseCase;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RouterRestTest {

    private static final String BODY_VALIDO = """
            {
              "nombres": "Ana",
              "apellidos": "Pérez",
              "fecha_nacimiento": "1995-05-20",
              "direccion": "Calle 1",
              "telefono": "3001234567",
              "correo_electronico": "ana@correo.com",
              "salario_base": 3500000
            }
            """;

    @Mock
    private RegistrarUsuarioUseCase useCase;

    private WebTestClient client;

    @BeforeEach
    void setUp() {
        RouterRest router = new RouterRest();
        client = WebTestClient
                .bindToRouterFunction(router.routerFunction(new UsuarioHandler(useCase), new GlobalExceptionHandler()))
                .build();
    }

    private WebTestClient.ResponseSpec post(String body) {
        return client.post().uri("/api/v1/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange();
    }

    @Test
    void registraUsuarioYResponde201() {
        when(useCase.registrar(any(User.class))).thenAnswer(inv ->
                Mono.just(inv.<User>getArgument(0).toBuilder().id(1L).build()));

        post(BODY_VALIDO)
                .expectStatus().isCreated()
                .expectHeader().location("/api/v1/usuarios/1")
                .expectBody()
                .jsonPath("$.id").isEqualTo(1)
                .jsonPath("$.correo_electronico").isEqualTo("ana@correo.com")
                .jsonPath("$.salario_base").isEqualTo(3500000)
                .jsonPath("$.fecha_nacimiento").isEqualTo("1995-05-20");
    }

    @Test
    void responde400ConLosErroresDeValidacion() {
        when(useCase.registrar(any(User.class)))
                .thenReturn(Mono.error(new ValidacionException(List.of("El campo nombres es obligatorio"))));

        post(BODY_VALIDO)
                .expectStatus().isBadRequest()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("VALIDACION")
                .jsonPath("$.errores[0]").isEqualTo("El campo nombres es obligatorio");
    }

    @Test
    void responde409SiElCorreoYaExiste() {
        when(useCase.registrar(any(User.class)))
                .thenReturn(Mono.error(new CorreoYaRegistradoException("ana@correo.com")));

        post(BODY_VALIDO)
                .expectStatus().isEqualTo(409)
                .expectBody().jsonPath("$.codigo").isEqualTo("CORREO_DUPLICADO");
    }

    @Test
    void responde400SiElSalarioNoEsNumerico() {
        post(BODY_VALIDO.replace("3500000", "\"mucho\""))
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.codigo").isEqualTo("FORMATO_INVALIDO");
    }

    @Test
    void responde400SiNoHayCuerpo() {
        client.post().uri("/api/v1/usuarios").contentType(MediaType.APPLICATION_JSON).exchange()
                .expectStatus().isBadRequest()
                .expectBody().jsonPath("$.codigo").isEqualTo("VALIDACION");
    }

    @Test
    void responde500SinExponerDetallesTecnicos() {
        when(useCase.registrar(any(User.class)))
                .thenReturn(Mono.error(new IllegalStateException("conexión rechazada a 10.0.0.5")));

        post(BODY_VALIDO)
                .expectStatus().is5xxServerError()
                .expectBody()
                .jsonPath("$.codigo").isEqualTo("ERROR_INTERNO")
                .jsonPath("$.mensaje").isEqualTo(GlobalExceptionHandler.MENSAJE_ERROR_INTERNO);
    }

    @Test
    void mapeaElCuerpoAlModeloDeDominio() {
        when(useCase.registrar(any(User.class))).thenAnswer(inv -> {
            User u = inv.getArgument(0);
            boolean ok = u.getSalarioBase().compareTo(new BigDecimal("3500000")) == 0
                    && u.getFechaNacimiento().getYear() == 1995;
            return ok ? Mono.just(u.toBuilder().id(2L).build()) : Mono.error(new IllegalStateException());
        });

        post(BODY_VALIDO).expectStatus().isCreated();
    }
}
