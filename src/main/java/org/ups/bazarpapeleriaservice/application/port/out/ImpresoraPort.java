package org.ups.bazarpapeleriaservice.application.port.out;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Puerto de salida que ejecuta la impresión de un trabajo ya confirmado. Se invoca
 * ÚNICAMENTE al confirmar una cotización; nunca al cotizar ni al cancelar (FR-006/FR-008).
 */
public interface ImpresoraPort {

    void imprimir(Cotizacion cotizacion);
}
