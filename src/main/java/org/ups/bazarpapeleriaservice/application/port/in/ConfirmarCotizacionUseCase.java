package org.ups.bazarpapeleriaservice.application.port.in;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Confirma una cotización (COTIZADA → CONFIRMADA) y ejecuta la impresión exactamente una
 * vez con el precio congelado (FR-007, FR-009).
 */
public interface ConfirmarCotizacionUseCase {

    Cotizacion confirmar(Long id);
}
