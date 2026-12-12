package pe.edu.unsch.apiestudiantes.exception;

/**
 * Se lanza cuando se intenta registrar un dato unico repetido (por ejemplo el correo).
 * Se traduce a HTTP 409 Conflict.
 */
public class RecursoDuplicadoException extends RuntimeException {

    public RecursoDuplicadoException(String mensaje) {
        super(mensaje);
    }
}
