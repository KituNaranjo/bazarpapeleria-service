package org.ups.bazarpapeleriaservice.infrastructure.web;

import java.math.BigDecimal;

import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Traduce entre el dominio y los DTOs generados por openapi-generator (paquete
 * {@code org.ups.bazarpapeleriaservice.model}). Los DTOs se referencian por nombre
 * completamente cualificado porque comparten nombre simple con las clases de dominio.
 */
final class DtoMapper {

    private DtoMapper() {
    }

    static org.ups.bazarpapeleriaservice.model.Cotizacion aDto(Cotizacion c) {
        return new org.ups.bazarpapeleriaservice.model.Cotizacion()
                .id(c.getId())
                .numeroPaginas(c.getNumeroPaginas())
                .tipoImpresion(tipoDto(c.getTipoImpresion()))
                .valorPorHojaAplicado(aDouble(c.getValorPorHojaAplicado()))
                .total(aDouble(c.getTotal()))
                .estado(estadoDto(c.getEstado()))
                .origenConteo(origenDto(c.getOrigenConteo()));
    }

    static org.ups.bazarpapeleriaservice.model.Tarifa aDto(Tarifa t) {
        return new org.ups.bazarpapeleriaservice.model.Tarifa()
                .tipo(tipoDto(t.getTipo()))
                .valorPorHoja(aDouble(t.getValorPorHoja()));
    }

    static TipoImpresion aDominio(org.ups.bazarpapeleriaservice.model.TipoImpresion tipo) {
        return TipoImpresion.valueOf(tipo.name());
    }

    static OrigenConteo aDominioOrigen(org.ups.bazarpapeleriaservice.model.OrigenConteo origen) {
        return origen == null ? OrigenConteo.MANUAL : OrigenConteo.valueOf(origen.name());
    }

    static BigDecimal aBigDecimal(Double valor) {
        return valor == null ? null : BigDecimal.valueOf(valor);
    }

    private static org.ups.bazarpapeleriaservice.model.TipoImpresion tipoDto(TipoImpresion tipo) {
        return org.ups.bazarpapeleriaservice.model.TipoImpresion.valueOf(tipo.name());
    }

    private static org.ups.bazarpapeleriaservice.model.EstadoCotizacion estadoDto(
            org.ups.bazarpapeleriaservice.domain.model.EstadoCotizacion estado) {
        return org.ups.bazarpapeleriaservice.model.EstadoCotizacion.valueOf(estado.name());
    }

    private static org.ups.bazarpapeleriaservice.model.OrigenConteo origenDto(OrigenConteo origen) {
        return org.ups.bazarpapeleriaservice.model.OrigenConteo.valueOf(origen.name());
    }

    private static Double aDouble(BigDecimal valor) {
        return valor == null ? null : valor.doubleValue();
    }
}
