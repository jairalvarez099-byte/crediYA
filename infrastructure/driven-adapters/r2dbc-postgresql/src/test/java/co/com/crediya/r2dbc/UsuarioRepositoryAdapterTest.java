package co.com.crediya.r2dbc;

import co.com.crediya.model.exceptions.CorreoYaRegistradoException;
import co.com.crediya.model.user.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DuplicateKeyException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UsuarioRepositoryAdapterTest {

    @Mock
    private UsuarioReactiveRepository repository;

    private UsuarioRepositoryAdapter adapter;

    private final User user = User.builder()
            .nombres("Ana").apellidos("Pérez").fechaNacimiento(LocalDate.of(1995, 5, 20))
            .direccion("Calle 1").telefono("300").correoElectronico("ana@correo.com")
            .salarioBase(new BigDecimal("1000000")).build();

    @BeforeEach
    void setUp() {
        adapter = new UsuarioRepositoryAdapter(repository);
    }

    @Test
    void guardaYConvierteAModeloDeDominio() {
        when(repository.save(any(UsuarioEntity.class)))
                .thenAnswer(inv -> {
                    UsuarioEntity e = inv.getArgument(0);
                    e.setId(7L);
                    return Mono.just(e);
                });

        StepVerifier.create(adapter.save(user))
                .expectNextMatches(u -> u.getId() == 7L && u.getCorreoElectronico().equals("ana@correo.com")
                        && u.getSalarioBase().compareTo(new BigDecimal("1000000")) == 0)
                .verifyComplete();
    }

    @Test
    void convierteLlaveDuplicadaEnCorreoYaRegistrado() {
        when(repository.save(any(UsuarioEntity.class))).thenReturn(Mono.error(new DuplicateKeyException("dup")));

        StepVerifier.create(adapter.save(user)).expectError(CorreoYaRegistradoException.class).verify();
    }

    @Test
    void consultaSiElCorreoExiste() {
        when(repository.existsByCorreoElectronico("ana@correo.com")).thenReturn(Mono.just(true));

        StepVerifier.create(adapter.existsByCorreoElectronico("ana@correo.com"))
                .expectNext(true)
                .verifyComplete();
    }
}
