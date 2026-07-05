package org.ups.bazarpapeleriaservice.application.service;

import org.ups.bazarpapeleriaservice.application.port.in.CancelarCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Cancela la cotización: transiciona a CANCELADA sin invocar la impresora (no imprime ni
 * consume insumo, FR-008).
 */
public class CancelarCotizacionService implements CancelarCotizacionUseCase {

    private final CotizacionRepositoryPort cotizacionRepository;

    public CancelarCotizacionService(CotizacionRepositoryPort cotizacionRepository) {
        this.cotizacionRepository = cotizacionRepository;
    }

    @Override
    public Cotizacion cancelar(Long id) {
        Cotizacion cotizacion = cotizacionRepository.buscarPorId(id)
                .orElseThrow(() -> new CotizacionNoEncontradaException(
                        "No existe una cotización con id " + id));
        cotizacion.cancelar();
        return cotizacionRepository.guardar(cotizacion);
    }
}
