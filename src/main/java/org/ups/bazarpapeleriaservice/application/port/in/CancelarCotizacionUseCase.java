package org.ups.bazarpapeleriaservice.application.port.in;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Cancela una cotización (COTIZADA → CANCELADA) sin imprimir ni consumir insumo (FR-008).
 */
public interface CancelarCotizacionUseCase {

    Cotizacion cancelar(Long id);
}
