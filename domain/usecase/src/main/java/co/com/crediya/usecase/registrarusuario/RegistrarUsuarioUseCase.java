// HU-01 | PASO 6 | CAPA: DOMINIO
// CORAZÓN DE LA HU-01. No usa @Service: así el dominio no depende de Spring.
package co.com.crediya.usecase.registrarusuario;

import co.com.crediya.model.exceptions.CorreoYaRegistradoException;
import co.com.crediya.model.exceptions.ValidacionException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Locale;

/**
 * Caso de uso HU-01: Registrar usuarios en el sistema.
 * Orquesta: normalizar -> validar -> verificar correo único -> guardar.
 * Solo depende del puerto UserRepository, nunca de una base de datos concreta.
 */
@RequiredArgsConstructor
public class RegistrarUsuarioUseCase {

    // Depende de la INTERFAZ (puerto), no de PostgreSQL
    private final UserRepository userRepository;

    public Mono<User> registrar(User user) {
        // 6.1 Inicia el flujo. Si el usuario es null, error
        return Mono.justOrEmpty(user)
                .switchIfEmpty(Mono.error(new ValidacionException(List.of("Los datos del usuario son obligatorios"))))
                // 6.2 Limpia los datos. map porque es una transformación directa
                .map(this::normalizar)
                // 6.3 Aplica las reglas (PASO 7). Si algo falla, el flujo se corta aquí
                .flatMap(this::validar)
                // 6.4 Consulta si el correo ya existe
                .flatMap(this::verificarCorreoDisponible)
                // 6.5 Guarda a través del puerto (PASO 8)
                .flatMap(userRepository::save);
    }

    private Mono<User> validar(User user) {
        List<String> errores = UsuarioValidator.validar(user);
        // Sin errores continúa, con errores lanza ValidacionException (400)
        return errores.isEmpty() ? Mono.just(user) : Mono.error(new ValidacionException(errores));
    }

    private Mono<User> verificarCorreoDisponible(User user) {
        return userRepository.existsByCorreoElectronico(user.getCorreoElectronico())
                // Si existe lanza CorreoYaRegistradoException (409), si no, continúa
                .flatMap(existe -> Boolean.TRUE.equals(existe)
                        ? Mono.<User>error(new CorreoYaRegistradoException(user.getCorreoElectronico()))
                        : Mono.just(user));
    }

    private User normalizar(User user) {
        return user.toBuilder()
                // id en null para que sea un registro nuevo (INSERT)
                .id(null)
                .nombres(limpiar(user.getNombres()))
                .apellidos(limpiar(user.getApellidos()))
                .direccion(limpiar(user.getDireccion()))
                .telefono(limpiar(user.getTelefono()))
                // Correo en minúscula: ANA@x.com y ana@x.com cuentan como el mismo
                .correoElectronico(user.getCorreoElectronico() == null
                        ? null
                        : user.getCorreoElectronico().trim().toLowerCase(Locale.ROOT))
                .build();
    }

    private static String limpiar(String valor) {
        return valor == null ? null : valor.trim();
    }
}
