package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import java.util.Optional;

import org.springframework.stereotype.Repository;

import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Adaptador de salida que implementa {@link CotizacionRepositoryPort} sobre Spring Data
 * JPA. Traduce entre el dominio y la entidad JPA preservando el identidad.
 */
@Repository
public class CotizacionRepositoryAdapter implements CotizacionRepositoryPort {

    private final CotizacionSpringRepository springRepository;

    public CotizacionRepositoryAdapter(CotizacionSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public Cotizacion guardar(Cotizacion cotizacion) {
        CotizacionJpaEntity guardada = springRepository.save(aEntidad(cotizacion));
        return aDominio(guardada);
    }

    @Override
    public Optional<Cotizacion> buscarPorId(Long id) {
        return springRepository.findById(id).map(CotizacionRepositoryAdapter::aDominio);
    }

    private static CotizacionJpaEntity aEntidad(Cotizacion c) {
        return new CotizacionJpaEntity(c.getId(), c.getNumeroPaginas(), c.getTipoImpresion(),
                c.getValorPorHojaAplicado(), c.getTotal(), c.getEstado(), c.getOrigenConteo(),
                c.getCreadaEn());
    }

    private static Cotizacion aDominio(CotizacionJpaEntity e) {
        return new Cotizacion(e.getId(), e.getNumeroPaginas(), e.getTipoImpresion(),
                e.getValorPorHojaAplicado(), e.getTotal(), e.getEstado(), e.getOrigenConteo(),
                e.getCreadaEn());
    }
}
