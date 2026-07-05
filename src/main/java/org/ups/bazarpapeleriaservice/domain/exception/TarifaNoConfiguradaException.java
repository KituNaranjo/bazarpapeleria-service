package org.ups.bazarpapeleriaservice.domain.exception;

/**
 * Se lanza al intentar cotizar un tipo de impresión cuya tarifa vigente no está configurada.
 */
public class TarifaNoConfiguradaException extends RuntimeException {
    public TarifaNoConfiguradaException(String mensaje) {
        super(mensaje);
    }
}
