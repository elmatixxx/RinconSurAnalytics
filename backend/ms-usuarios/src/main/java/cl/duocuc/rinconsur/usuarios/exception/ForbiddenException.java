package cl.duocuc.rinconsur.usuarios.exception;

/** El usuario está autenticado pero su rol no permite la operación (HTTP 403). */
public class ForbiddenException extends RuntimeException {
    public ForbiddenException(String message) { super(message); }
}
