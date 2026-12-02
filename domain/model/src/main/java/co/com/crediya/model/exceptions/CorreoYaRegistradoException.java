package co.com.crediya.model.exceptions;

/**
 * Error de negocio: el correo ya pertenece a otro solicitante.
 * Se traduce a HTTP 409 (Conflict) en el adaptador de entrada.
 */
public class CorreoYaRegistradoException extends RuntimeException {

    public CorreoYaRegistradoException(String correoElectronico) {
        super("El correo electrónico " + correoElectronico + " ya está registrado");
    }
}
