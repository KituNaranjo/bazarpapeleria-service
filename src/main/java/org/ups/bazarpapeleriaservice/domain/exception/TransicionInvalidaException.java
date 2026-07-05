package org.ups.bazarpapeleriaservice.domain.exception;

/**
 * Se lanza al intentar una transición de estado no permitida sobre una cotización
 * (p. ej., confirmar o cancelar una cotización que no está en estado COTIZADA).
 */
public class TransicionInvalidaException extends RuntimeException {
    public TransicionInvalidaException(String mensaje) {
        super(mensaje);
    }
}
