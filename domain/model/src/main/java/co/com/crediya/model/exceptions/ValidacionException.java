package co.com.crediya.model.exceptions;

import lombok.Getter;

import java.util.List;

/**
 * Error de negocio: los datos enviados no cumplen las reglas (campos obligatorios, formato, rangos).
 * Se traduce a HTTP 400 en el adaptador de entrada.
 */
@Getter
public class ValidacionException extends RuntimeException {

    private final transient List<String> errores;

    public ValidacionException(List<String> errores) {
        super("Los datos del usuario no son válidos");
        this.errores = List.copyOf(errores);
    }
}
