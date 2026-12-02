package co.com.crediya.usecase.registrarusuario;

import co.com.crediya.model.exceptions.CorreoYaRegistradoException;
import co.com.crediya.model.exceptions.ValidacionException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class RegistrarUsuarioUseCaseTest {

    @Mock
    private UserRepository userRepository;

    private RegistrarUsuarioUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new RegistrarUsuarioUseCase(userRepository);
    }

    private User usuarioValido() {
        return User.builder()
                .nombres("  Ana María ")
                .apellidos("Pérez Gómez")
                .fechaNacimiento(LocalDate.of(1995, 5, 20))
                .direccion("Calle 10 # 20-30")
                .telefono("3001234567")
                .correoElectronico("Ana.Perez@Correo.com ")
                .salarioBase(new BigDecimal("3500000"))
                .build();
    }

    @Test
    void registraUsuarioValidoYNormalizaDatos() {
        when(userRepository.existsByCorreoElectronico("ana.perez@correo.com")).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class)))
                .thenAnswer(inv -> Mono.just(inv.<User>getArgument(0).toBuilder().id(1L).build()));

        StepVerifier.create(useCase.registrar(usuarioValido()))
                .expectNextMatches(u -> u.getId() == 1L
                        && u.getNombres().equals("Ana María")
                        && u.getCorreoElectronico().equals("ana.perez@correo.com"))
                .verifyComplete();
    }

    @Test
    void fallaSiElCorreoYaEstaRegistrado() {
        when(userRepository.existsByCorreoElectronico(anyString())).thenReturn(Mono.just(true));

        StepVerifier.create(useCase.registrar(usuarioValido()))
                .expectError(CorreoYaRegistradoException.class)
                .verify();
        verify(userRepository, never()).save(any());
    }

    @Test
    void fallaSiFaltanCamposObligatorios() {
        User sinDatos = User.builder().nombres(" ").build();

        StepVerifier.create(useCase.registrar(sinDatos))
                .expectErrorMatches(e -> e instanceof ValidacionException ve && ve.getErrores().size() == 4)
                .verify();
        verify(userRepository, never()).existsByCorreoElectronico(anyString());
    }

    @Test
    void fallaSiElCorreoTieneFormatoInvalido() {
        User user = usuarioValido().toBuilder().correoElectronico("ana.correo.com").build();

        StepVerifier.create(useCase.registrar(user))
                .expectErrorMatches(e -> e instanceof ValidacionException ve
                        && ve.getErrores().contains("El campo correo_electronico no tiene un formato de email válido"))
                .verify();
    }

    @Test
    void fallaSiElSalarioEstaFueraDeRango() {
        User mayor = usuarioValido().toBuilder().salarioBase(new BigDecimal("15000001")).build();
        User negativo = usuarioValido().toBuilder().salarioBase(new BigDecimal("-1")).build();

        StepVerifier.create(useCase.registrar(mayor)).expectError(ValidacionException.class).verify();
        StepVerifier.create(useCase.registrar(negativo)).expectError(ValidacionException.class).verify();
    }

    @Test
    void aceptaLosLimitesExactosDelSalario() {
        when(userRepository.existsByCorreoElectronico(anyString())).thenReturn(Mono.just(false));
        when(userRepository.save(any(User.class))).thenAnswer(inv -> Mono.just(inv.<User>getArgument(0)));

        StepVerifier.create(useCase.registrar(usuarioValido().toBuilder().salarioBase(BigDecimal.ZERO).build()))
                .expectNextCount(1).verifyComplete();
        StepVerifier.create(useCase.registrar(usuarioValido().toBuilder().salarioBase(new BigDecimal("15000000")).build()))
                .expectNextCount(1).verifyComplete();
    }

    @Test
    void fallaSiLaFechaDeNacimientoEsFutura() {
        User user = usuarioValido().toBuilder().fechaNacimiento(LocalDate.now().plusDays(1)).build();

        StepVerifier.create(useCase.registrar(user)).expectError(ValidacionException.class).verify();
    }

    @Test
    void fallaSiNoLlegaUsuario() {
        StepVerifier.create(useCase.registrar(null)).expectError(ValidacionException.class).verify();
    }
}
