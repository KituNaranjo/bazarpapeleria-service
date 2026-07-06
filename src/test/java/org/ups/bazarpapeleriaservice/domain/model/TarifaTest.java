package org.ups.bazarpapeleriaservice.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.domain.exception.TarifaInvalidaException;

/**
 * Pruebas de dominio (BDD) para {@link Tarifa}: regla valor por hoja &gt; 0.
 */
class TarifaTest {

    @Test
    void dadoValorPositivo_cuandoSeCreaTarifa_entoncesSeConstruye() {
        Tarifa tarifa = new Tarifa(TipoImpresion.COLOR, new BigDecimal("0.25"));

        assertThat(tarifa.getTipo()).isEqualTo(TipoImpresion.COLOR);
        assertThat(tarifa.getValorPorHoja()).isEqualByComparingTo("0.25");
        assertThat(tarifa.toString()).contains("COLOR");
    }

    @Test
    void dadoValorCero_cuandoSeCreaTarifa_entoncesFalla() {
        assertThatThrownBy(() -> new Tarifa(TipoImpresion.BLANCO_NEGRO, BigDecimal.ZERO))
                .isInstanceOf(TarifaInvalidaException.class);
    }

    @Test
    void dadoValorNegativo_cuandoSeCreaTarifa_entoncesFalla() {
        assertThatThrownBy(() -> new Tarifa(TipoImpresion.BLANCO_NEGRO, new BigDecimal("-10")))
                .isInstanceOf(TarifaInvalidaException.class);
    }

    @Test
    void dadoValorNulo_cuandoSeCreaTarifa_entoncesFalla() {
        assertThatThrownBy(() -> new Tarifa(TipoImpresion.BLANCO_NEGRO, null))
                .isInstanceOf(TarifaInvalidaException.class);
    }

    @Test
    void dadoTipoNulo_cuandoSeCreaTarifa_entoncesFalla() {
        assertThatThrownBy(() -> new Tarifa(null, new BigDecimal("0.10")))
                .isInstanceOf(TarifaInvalidaException.class);
    }

    @Test
    void dadasDosTarifasEquivalentes_cuandoSeComparan_entoncesSonIguales() {
        Tarifa a = new Tarifa(TipoImpresion.COLOR, new BigDecimal("0.25"));
        Tarifa b = new Tarifa(TipoImpresion.COLOR, new BigDecimal("0.250"));
        Tarifa distinta = new Tarifa(TipoImpresion.BLANCO_NEGRO, new BigDecimal("0.10"));

        assertThat(a).isEqualTo(b).hasSameHashCodeAs(b);
        assertThat(a).isNotEqualTo(distinta);
        assertThat(a).isEqualTo(a);
        assertThat(a).isNotEqualTo(null);
        assertThat(a).isNotEqualTo("otro-tipo");
    }
}
