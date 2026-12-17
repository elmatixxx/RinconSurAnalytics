package cl.duocuc.rinconsur.usuarios.exception;

/** Credenciales incorrectas. Se traduce a HTTP 401. */
public class UnauthorizedException extends RuntimeException {
    public UnauthorizedException(String message) { super(message); }
}
