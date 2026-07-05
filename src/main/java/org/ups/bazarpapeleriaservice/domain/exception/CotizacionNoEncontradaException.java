package org.ups.bazarpapeleriaservice.domain.exception;

/**
 * Se lanza cuando no existe una cotización con el identificador solicitado.
 */
public class CotizacionNoEncontradaException extends RuntimeException {
    public CotizacionNoEncontradaException(String mensaje) {
        super(mensaje);
    }
}
