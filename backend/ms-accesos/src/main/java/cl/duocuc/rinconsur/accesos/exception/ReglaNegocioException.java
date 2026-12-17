package cl.duocuc.rinconsur.accesos.exception;

/** Los datos tienen buen formato pero incumplen una regla del negocio (HTTP 400). */
public class ReglaNegocioException extends RuntimeException {
    public ReglaNegocioException(String message) { super(message); }
}
