package org.ups.bazarpapeleriaservice.application.port.in;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Consulta una cotización por identificador.
 */
public interface ObtenerCotizacionUseCase {

    Cotizacion obtener(Long id);
}
