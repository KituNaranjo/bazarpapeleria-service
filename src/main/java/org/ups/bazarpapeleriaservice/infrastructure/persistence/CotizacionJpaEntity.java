package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import java.math.BigDecimal;
import java.time.Instant;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import org.ups.bazarpapeleriaservice.domain.model.EstadoCotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Entidad JPA que refleja la tabla {@code cotizacion}. El id lo genera la base de datos
 * (IDENTITY definida en db/schema.sql).
 */
@Entity
@Table(name = "cotizacion")
public class CotizacionJpaEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "numero_paginas", nullable = false)
    private int numeroPaginas;

    @Enumerated(EnumType.STRING)
    @Column(name = "tipo_impresion", nullable = false, length = 20)
    private TipoImpresion tipoImpresion;

    @Column(name = "valor_por_hoja_aplicado", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorPorHojaAplicado;

    @Column(name = "total", nullable = false, precision = 12, scale = 2)
    private BigDecimal total;

    @Enumerated(EnumType.STRING)
    @Column(name = "estado", nullable = false, length = 20)
    private EstadoCotizacion estado;

    @Enumerated(EnumType.STRING)
    @Column(name = "origen_conteo", nullable = false, length = 20)
    private OrigenConteo origenConteo;

    @Column(name = "creada_en", nullable = false)
    private Instant creadaEn;

    protected CotizacionJpaEntity() {
        // Requerido por JPA.
    }

    public CotizacionJpaEntity(Long id, int numeroPaginas, TipoImpresion tipoImpresion,
                               BigDecimal valorPorHojaAplicado, BigDecimal total,
                               EstadoCotizacion estado, OrigenConteo origenConteo, Instant creadaEn) {
        this.id = id;
        this.numeroPaginas = numeroPaginas;
        this.tipoImpresion = tipoImpresion;
        this.valorPorHojaAplicado = valorPorHojaAplicado;
        this.total = total;
        this.estado = estado;
        this.origenConteo = origenConteo;
        this.creadaEn = creadaEn;
    }

    public Long getId() {
        return id;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public TipoImpresion getTipoImpresion() {
        return tipoImpresion;
    }

    public BigDecimal getValorPorHojaAplicado() {
        return valorPorHojaAplicado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public EstadoCotizacion getEstado() {
        return estado;
    }

    public OrigenConteo getOrigenConteo() {
        return origenConteo;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }
}
