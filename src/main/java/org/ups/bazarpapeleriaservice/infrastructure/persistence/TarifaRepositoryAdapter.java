package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Repository;

import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Adaptador de salida que implementa {@link TarifaRepositoryPort} sobre Spring Data JPA.
 * Traduce entre el dominio ({@link Tarifa}) y la entidad JPA en la frontera.
 */
@Repository
public class TarifaRepositoryAdapter implements TarifaRepositoryPort {

    private final TarifaSpringRepository springRepository;

    public TarifaRepositoryAdapter(TarifaSpringRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public Optional<Tarifa> buscarPorTipo(TipoImpresion tipo) {
        return springRepository.findById(tipo).map(TarifaRepositoryAdapter::aDominio);
    }

    @Override
    public Tarifa guardar(Tarifa tarifa) {
        TarifaJpaEntity guardada = springRepository.save(
                new TarifaJpaEntity(tarifa.getTipo(), tarifa.getValorPorHoja()));
        return aDominio(guardada);
    }

    @Override
    public List<Tarifa> listar() {
        return springRepository.findAll().stream()
                .map(TarifaRepositoryAdapter::aDominio)
                .toList();
    }

    private static Tarifa aDominio(TarifaJpaEntity entity) {
        return new Tarifa(entity.getTipo(), entity.getValorPorHoja());
    }
}
