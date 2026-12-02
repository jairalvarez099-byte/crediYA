// HU-01 | PASO 9 | CAPA: SALIDA
// ADAPTADOR: implementa el puerto con PostgreSQL. Si cambia la BD, se crea otro adaptador.
package co.com.crediya.r2dbc;

import co.com.crediya.model.exceptions.CorreoYaRegistradoException;
import co.com.crediya.model.user.User;
import co.com.crediya.model.user.gateways.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

/**
 * Adaptador de salida: implementa el puerto UserRepository usando PostgreSQL vía R2DBC.
 */
@Slf4j
@Repository
@RequiredArgsConstructor
public class UsuarioRepositoryAdapter implements UserRepository {

    private final UsuarioReactiveRepository repository;

    @Override
    // Criterio: operación transaccional, si falla se hace rollback
    @Transactional
    public Mono<User> save(User user) {
        // 9.1 User -> Entity y se guarda
        return repository.save(toEntity(user))
                // 9.2 La Entity guardada (ya con id) vuelve a ser User
                .map(UsuarioRepositoryAdapter::toDomain)
                .doOnSubscribe(s -> log.debug("Guardando usuario con correo {}", user.getCorreoElectronico()))
                .doOnSuccess(u -> log.info("Usuario guardado en base de datos con id {}", u.getId()))
                // 9.3 Dos peticiones a la vez con el mismo correo: el UNIQUE rechaza una y aquí pasa a 409
                .onErrorMap(DuplicateKeyException.class,
                        e -> new CorreoYaRegistradoException(user.getCorreoElectronico()));
    }

    @Override
    public Mono<Boolean> existsByCorreoElectronico(String correoElectronico) {
        return repository.existsByCorreoElectronico(correoElectronico)
                .doOnNext(existe -> log.debug("Correo {} ya registrado: {}", correoElectronico, existe));
    }

    // Traductor: dominio -> tabla
    static UsuarioEntity toEntity(User user) {
        return UsuarioEntity.builder()
                .id(user.getId())
                .nombres(user.getNombres())
                .apellidos(user.getApellidos())
                .fechaNacimiento(user.getFechaNacimiento())
                .direccion(user.getDireccion())
                .telefono(user.getTelefono())
                .correoElectronico(user.getCorreoElectronico())
                .salarioBase(user.getSalarioBase())
                .build();
    }

    // Traductor: tabla -> dominio
    static User toDomain(UsuarioEntity entity) {
        return User.builder()
                .id(entity.getId())
                .nombres(entity.getNombres())
                .apellidos(entity.getApellidos())
                .fechaNacimiento(entity.getFechaNacimiento())
                .direccion(entity.getDireccion())
                .telefono(entity.getTelefono())
                .correoElectronico(entity.getCorreoElectronico())
                .salarioBase(entity.getSalarioBase())
                .build();
    }
}
