package org.ups.bazarpapeleriaservice.application.service;

import org.ups.bazarpapeleriaservice.application.port.in.ObtenerCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Consulta una cotización por identificador.
 */
public class ObtenerCotizacionService implements ObtenerCotizacionUseCase {

    private final CotizacionRepositoryPort cotizacionRepository;

    public ObtenerCotizacionService(CotizacionRepositoryPort cotizacionRepository) {
        this.cotizacionRepository = cotizacionRepository;
    }

    @Override
    public Cotizacion obtener(Long id) {
        return cotizacionRepository.buscarPorId(id)
                .orElseThrow(() -> new CotizacionNoEncontradaException(
                        "No existe una cotización con id " + id));
    }
}
