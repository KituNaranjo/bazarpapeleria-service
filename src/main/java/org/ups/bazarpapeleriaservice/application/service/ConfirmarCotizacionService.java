package org.ups.bazarpapeleriaservice.application.service;

import org.ups.bazarpapeleriaservice.application.port.in.ConfirmarCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.application.port.out.ImpresoraPort;
import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Confirma la cotización: transiciona a CONFIRMADA y ejecuta la impresión exactamente una
 * vez con el precio congelado. Si la cotización no está en COTIZADA, la transición falla
 * antes de imprimir, garantizando que no se consuma insumo indebidamente.
 */
public class ConfirmarCotizacionService implements ConfirmarCotizacionUseCase {

    private final CotizacionRepositoryPort cotizacionRepository;
    private final ImpresoraPort impresora;

    public ConfirmarCotizacionService(CotizacionRepositoryPort cotizacionRepository,
                                      ImpresoraPort impresora) {
        this.cotizacionRepository = cotizacionRepository;
        this.impresora = impresora;
    }

    @Override
    public Cotizacion confirmar(Long id) {
        Cotizacion cotizacion = cotizacionRepository.buscarPorId(id)
                .orElseThrow(() -> new CotizacionNoEncontradaException(
                        "No existe una cotización con id " + id));
        cotizacion.confirmar();
        impresora.imprimir(cotizacion);
        return cotizacionRepository.guardar(cotizacion);
    }
}
