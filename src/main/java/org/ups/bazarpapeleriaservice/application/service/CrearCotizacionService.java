package org.ups.bazarpapeleriaservice.application.service;

import org.ups.bazarpapeleriaservice.application.port.in.CrearCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.PaginasInvalidasException;
import org.ups.bazarpapeleriaservice.domain.exception.TarifaNoConfiguradaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Crea una cotización: valida las páginas, lee la tarifa vigente (fallando si no está
 * configurada), calcula el total congelando la tarifa y persiste en estado COTIZADA. No
 * ejecuta impresión ni consume insumo (FR-004, FR-005, FR-006, FR-013, FR-014).
 */
public class CrearCotizacionService implements CrearCotizacionUseCase {

    private final TarifaRepositoryPort tarifaRepository;
    private final CotizacionRepositoryPort cotizacionRepository;

    public CrearCotizacionService(TarifaRepositoryPort tarifaRepository,
                                  CotizacionRepositoryPort cotizacionRepository) {
        this.tarifaRepository = tarifaRepository;
        this.cotizacionRepository = cotizacionRepository;
    }

    @Override
    public Cotizacion crear(int numeroPaginas, TipoImpresion tipoImpresion, OrigenConteo origenConteo) {
        if (numeroPaginas <= 0) {
            throw new PaginasInvalidasException("El número de páginas debe ser un entero positivo");
        }
        Tarifa tarifa = tarifaRepository.buscarPorTipo(tipoImpresion)
                .orElseThrow(() -> new TarifaNoConfiguradaException(
                        "No hay tarifa vigente configurada para el tipo " + tipoImpresion));
        Cotizacion cotizacion = Cotizacion.crear(numeroPaginas, tarifa, origenConteo);
        return cotizacionRepository.guardar(cotizacion);
    }
}
