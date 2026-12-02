// HU-01 | PASO 11 | CAPA: SALIDA
// Spring Data crea la implementación. Usa R2DBC (no bloqueante) en vez de JPA/JDBC.
package co.com.crediya.r2dbc;

import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

/**
 * Repositorio reactivo de Spring Data R2DBC. Spring genera la consulta
 * a partir del nombre del método (existsByCorreoElectronico).
 */
public interface UsuarioReactiveRepository extends ReactiveCrudRepository<UsuarioEntity, Long> {

    // Spring genera la consulta a partir del nombre del método
    Mono<Boolean> existsByCorreoElectronico(String correoElectronico);
}
