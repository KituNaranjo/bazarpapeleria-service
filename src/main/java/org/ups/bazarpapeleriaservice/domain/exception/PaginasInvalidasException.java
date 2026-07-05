package org.ups.bazarpapeleriaservice.domain.exception;

/**
 * Se lanza cuando el número de páginas no es un entero positivo.
 */
public class PaginasInvalidasException extends RuntimeException {
    public PaginasInvalidasException(String mensaje) {
        super(mensaje);
    }
}
