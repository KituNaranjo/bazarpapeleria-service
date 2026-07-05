package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Entidad JPA que refleja la tabla {@code tarifa}. Vive en infraestructura; el dominio no
 * la conoce (se traduce con mappers en el adaptador).
 */
@Entity
@Table(name = "tarifa")
public class TarifaJpaEntity {

    @Id
    @Enumerated(EnumType.STRING)
    @Column(name = "tipo", nullable = false, length = 20)
    private TipoImpresion tipo;

    @Column(name = "valor_por_hoja", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPorHoja;

    protected TarifaJpaEntity() {
        // Requerido por JPA.
    }

    public TarifaJpaEntity(TipoImpresion tipo, BigDecimal valorPorHoja) {
        this.tipo = tipo;
        this.valorPorHoja = valorPorHoja;
    }

    public TipoImpresion getTipo() {
        return tipo;
    }

    public BigDecimal getValorPorHoja() {
        return valorPorHoja;
    }
}
