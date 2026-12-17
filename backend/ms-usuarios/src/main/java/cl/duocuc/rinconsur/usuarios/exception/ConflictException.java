package cl.duocuc.rinconsur.usuarios.exception;

/** Conflicto de datos (ej. email duplicado). Se traduce a HTTP 409. */
public class ConflictException extends RuntimeException {
    public ConflictException(String message) { super(message); }
}
