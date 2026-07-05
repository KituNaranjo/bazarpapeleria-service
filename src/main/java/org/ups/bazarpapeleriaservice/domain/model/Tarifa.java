package org.ups.bazarpapeleriaservice.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

import org.ups.bazarpapeleriaservice.domain.exception.TarifaInvalidaException;

/**
 * Tarifa por hoja vigente para un tipo de impresión. Regla de negocio: el valor por hoja
 * DEBE ser estrictamente mayor que cero (FR-003). Entidad de dominio sin frameworks.
 */
public final class Tarifa {

    private final TipoImpresion tipo;
    private final BigDecimal valorPorHoja;

    public Tarifa(TipoImpresion tipo, BigDecimal valorPorHoja) {
        if (tipo == null) {
            throw new TarifaInvalidaException("El tipo de impresión es obligatorio");
        }
        if (valorPorHoja == null || valorPorHoja.signum() <= 0) {
            throw new TarifaInvalidaException("El valor por hoja debe ser mayor que cero");
        }
        this.tipo = tipo;
        this.valorPorHoja = valorPorHoja;
    }

    public TipoImpresion getTipo() {
        return tipo;
    }

    public BigDecimal getValorPorHoja() {
        return valorPorHoja;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Tarifa)) {
            return false;
        }
        Tarifa tarifa = (Tarifa) o;
        return tipo == tarifa.tipo && valorPorHoja.compareTo(tarifa.valorPorHoja) == 0;
    }

    @Override
    public int hashCode() {
        return Objects.hash(tipo, valorPorHoja.stripTrailingZeros());
    }

    @Override
    public String toString() {
        return "Tarifa{tipo=" + tipo + ", valorPorHoja=" + valorPorHoja + '}';
    }
}
