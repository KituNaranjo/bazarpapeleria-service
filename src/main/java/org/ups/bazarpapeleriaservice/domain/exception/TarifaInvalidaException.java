package org.ups.bazarpapeleriaservice.domain.exception;

/**
 * Se lanza cuando el valor por hoja de una tarifa no es válido (debe ser mayor que cero).
 */
public class TarifaInvalidaException extends RuntimeException {
    public TarifaInvalidaException(String mensaje) {
        super(mensaje);
    }
}
