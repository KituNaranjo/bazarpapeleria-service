package org.ups.bazarpapeleriaservice.domain.exception;

/**
 * Se lanza cuando un documento no puede contarse automáticamente por su formato;
 * el flujo debe recurrir a la entrada manual de páginas.
 */
public class FormatoNoSoportadoException extends RuntimeException {
    public FormatoNoSoportadoException(String mensaje) {
        super(mensaje);
    }
}
