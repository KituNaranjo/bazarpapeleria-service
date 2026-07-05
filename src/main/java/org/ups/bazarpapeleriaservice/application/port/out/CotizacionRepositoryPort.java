package org.ups.bazarpapeleriaservice.application.port.out;

import java.util.Optional;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Puerto de salida para persistir y consultar cotizaciones.
 */
public interface CotizacionRepositoryPort {

    Cotizacion guardar(Cotizacion cotizacion);

    Optional<Cotizacion> buscarPorId(Long id);
}
