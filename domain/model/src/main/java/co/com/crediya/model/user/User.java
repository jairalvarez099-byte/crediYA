// HU-01 | PASO 5 | CAPA: DOMINIO
// Modelo de negocio: qué es un usuario en CrediYa.
package co.com.crediya.model.user;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Modelo de dominio: representa al usuario (solicitante) de CrediYa.
 * No conoce nada de base de datos ni de HTTP (arquitectura hexagonal).
 */
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
// toBuilder permite crear una copia modificada (se usa en normalizar, PASO 6)
@Builder(toBuilder = true)
public class User {
    private Long id;
    private String nombres;
    private String apellidos;
    private LocalDate fechaNacimiento;
    private String direccion;
    private String telefono;
    private String correoElectronico;
    private BigDecimal salarioBase;
}
