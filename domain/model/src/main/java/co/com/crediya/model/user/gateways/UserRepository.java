// HU-01 | PASO 8 | CAPA: DOMINIO
// PUERTO DE SALIDA: interfaz que dice QUÉ se necesita, no CÓMO se hace.
package co.com.crediya.model.user.gateways;

import co.com.crediya.model.user.User;
import reactor.core.publisher.Mono;

/**
 * Puerto de salida (gateway). El dominio dice QUÉ necesita;
 * la infraestructura (adaptador R2DBC) decide CÓMO se hace.
 */
public interface UserRepository {

    // Guardar un usuario
    Mono<User> save(User user);

    // Saber si un correo ya está registrado
    Mono<Boolean> existsByCorreoElectronico(String correoElectronico);
}
