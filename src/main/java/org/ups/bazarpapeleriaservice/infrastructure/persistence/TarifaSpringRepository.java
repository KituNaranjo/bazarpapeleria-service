package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Repositorio Spring Data JPA para {@link TarifaJpaEntity} (clave primaria = tipo).
 */
public interface TarifaSpringRepository extends JpaRepository<TarifaJpaEntity, TipoImpresion> {
}
