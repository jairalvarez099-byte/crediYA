// HU-01 | PASO 4 | CAPA: ENTRADA
// Traductor: separa el contrato HTTP del modelo de negocio.
package co.com.crediya.api;

import co.com.crediya.api.dto.RegistrarUsuarioRequest;
import co.com.crediya.api.dto.UsuarioResponse;
import co.com.crediya.model.user.User;

/**
 * Traduce entre el contrato HTTP (DTOs) y el modelo de dominio.
 */
final class UsuarioMapper {

    private UsuarioMapper() {
    }

    // IDA: DTO -> User. No copia id porque lo genera la base de datos
    static User toDomain(RegistrarUsuarioRequest request) {
        return User.builder()
                .nombres(request.nombres())
                .apellidos(request.apellidos())
                .fechaNacimiento(request.fechaNacimiento())
                .direccion(request.direccion())
                .telefono(request.telefono())
                .correoElectronico(request.correoElectronico())
                .salarioBase(request.salarioBase())
                .build();
    }

    // VUELTA: User -> DTO de respuesta
    static UsuarioResponse toResponse(User user) {
        return new UsuarioResponse(
                user.getId(),
                user.getNombres(),
                user.getApellidos(),
                user.getFechaNacimiento(),
                user.getDireccion(),
                user.getTelefono(),
                user.getCorreoElectronico(),
                user.getSalarioBase());
    }
}
