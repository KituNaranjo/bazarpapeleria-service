package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Repositorio Spring Data JPA para {@link CotizacionJpaEntity}.
 */
public interface CotizacionSpringRepository extends JpaRepository<CotizacionJpaEntity, Long> {
}
