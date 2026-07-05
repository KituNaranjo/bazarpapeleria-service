package org.ups.bazarpapeleriaservice.application.port.in;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Crea una cotización mostrando el precio antes de imprimir. NO ejecuta impresión ni
 * consume insumo (FR-005, FR-006). Un {@code origenConteo} nulo se trata como MANUAL.
 */
public interface CrearCotizacionUseCase {

    Cotizacion crear(int numeroPaginas, TipoImpresion tipoImpresion, OrigenConteo origenConteo);
}
