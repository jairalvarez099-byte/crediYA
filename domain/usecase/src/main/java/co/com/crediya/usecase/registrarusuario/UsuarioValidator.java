// HU-01 | PASO 7 | CAPA: DOMINIO
// Criterios de aceptación de la HU-01. Devuelve TODOS los errores juntos.
package co.com.crediya.usecase.registrarusuario;

import co.com.crediya.model.user.User;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Reglas de validación de la HU-01 (criterios de aceptación).
 * Devuelve TODOS los errores encontrados, no solo el primero.
 */
final class UsuarioValidator {

    // Criterio: salario entre 0 y 15.000.000
    static final BigDecimal SALARIO_MINIMO = BigDecimal.ZERO;
    static final BigDecimal SALARIO_MAXIMO = new BigDecimal("15000000");
    // Criterio: formato de correo válido (expresión regular)
    private static final Pattern FORMATO_EMAIL =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private UsuarioValidator() {
    }

    static List<String> validar(User user) {
        List<String> errores = new ArrayList<>();
        // Criterio: nombres, apellidos, correo y salario son obligatorios
        validarObligatorio(user.getNombres(), "nombres", errores);
        validarObligatorio(user.getApellidos(), "apellidos", errores);
        validarCorreo(user.getCorreoElectronico(), errores);
        validarSalario(user.getSalarioBase(), errores);
        validarFechaNacimiento(user.getFechaNacimiento(), errores);
        return errores;
    }

    private static void validarObligatorio(String valor, String campo, List<String> errores) {
        if (valor == null || valor.isBlank()) {
            errores.add("El campo " + campo + " es obligatorio");
        }
    }

    private static void validarCorreo(String correo, List<String> errores) {
        if (correo == null || correo.isBlank()) {
            errores.add("El campo correo_electronico es obligatorio");
        } else if (!FORMATO_EMAIL.matcher(correo).matches()) {
            errores.add("El campo correo_electronico no tiene un formato de email válido");
        }
    }

    private static void validarSalario(BigDecimal salario, List<String> errores) {
        if (salario == null) {
            errores.add("El campo salario_base es obligatorio");
        } else if (salario.compareTo(SALARIO_MINIMO) < 0 || salario.compareTo(SALARIO_MAXIMO) > 0) {
            errores.add("El campo salario_base debe estar entre 0 y 15000000");
        }
    }

    private static void validarFechaNacimiento(LocalDate fechaNacimiento, List<String> errores) {
        // Validación adicional: es opcional, pero si viene no puede ser futura
        if (fechaNacimiento != null && fechaNacimiento.isAfter(LocalDate.now())) {
            errores.add("El campo fecha_nacimiento no puede ser una fecha futura");
        }
    }
}
