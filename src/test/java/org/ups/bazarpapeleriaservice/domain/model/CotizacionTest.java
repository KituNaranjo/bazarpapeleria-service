package org.ups.bazarpapeleriaservice.domain.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.domain.exception.PaginasInvalidasException;
import org.ups.bazarpapeleriaservice.domain.exception.TransicionInvalidaException;

/**
 * Pruebas de dominio (BDD) para {@link Cotizacion}: cálculo del total, estados y transiciones.
 */
class CotizacionTest {

    private static Tarifa tarifaColor() {
        return new Tarifa(TipoImpresion.COLOR, new BigDecimal("500.00"));
    }

    @Test
    void dadoDiezPaginasBn_cuandoSeCrea_entoncesTotalEsPaginasPorTarifaYEstadoCotizada() {
        Tarifa bn = new Tarifa(TipoImpresion.BLANCO_NEGRO, new BigDecimal("100.00"));

        Cotizacion cotizacion = Cotizacion.crear(10, bn, OrigenConteo.MANUAL);

        assertThat(cotizacion.getTotal()).isEqualByComparingTo("1000.00");
        assertThat(cotizacion.getEstado()).isEqualTo(EstadoCotizacion.COTIZADA);
        assertThat(cotizacion.getTipoImpresion()).isEqualTo(TipoImpresion.BLANCO_NEGRO);
        assertThat(cotizacion.getValorPorHojaAplicado()).isEqualByComparingTo("100.00");
        assertThat(cotizacion.getNumeroPaginas()).isEqualTo(10);
        assertThat(cotizacion.getOrigenConteo()).isEqualTo(OrigenConteo.MANUAL);
        assertThat(cotizacion.getCreadaEn()).isNotNull();
        assertThat(cotizacion.getId()).isNull();
    }

    @Test
    void dadaUnaHojaColor_cuandoSeCrea_entoncesTotalRefleaCostoRealMayorQueCero() {
        Cotizacion cotizacion = Cotizacion.crear(1, tarifaColor(), OrigenConteo.MANUAL);

        assertThat(cotizacion.getTotal()).isEqualByComparingTo("500.00");
        assertThat(cotizacion.getTotal().signum()).isPositive();
    }

    @Test
    void dadoOrigenNulo_cuandoSeCrea_entoncesSeAsumeManual() {
        Cotizacion cotizacion = Cotizacion.crear(2, tarifaColor(), null);

        assertThat(cotizacion.getOrigenConteo()).isEqualTo(OrigenConteo.MANUAL);
    }

    @Test
    void dadoNumeroPaginasNoPositivo_cuandoSeCrea_entoncesFalla() {
        assertThatThrownBy(() -> Cotizacion.crear(0, tarifaColor(), OrigenConteo.MANUAL))
                .isInstanceOf(PaginasInvalidasException.class);
    }

    @Test
    void dadaCotizada_cuandoSeConfirma_entoncesQuedaConfirmada() {
        Cotizacion cotizacion = Cotizacion.crear(3, tarifaColor(), OrigenConteo.AUTOMATICO);

        cotizacion.confirmar();

        assertThat(cotizacion.getEstado()).isEqualTo(EstadoCotizacion.CONFIRMADA);
    }

    @Test
    void dadaCotizada_cuandoSeCancela_entoncesQuedaCancelada() {
        Cotizacion cotizacion = Cotizacion.crear(3, tarifaColor(), OrigenConteo.AUTOMATICO);

        cotizacion.cancelar();

        assertThat(cotizacion.getEstado()).isEqualTo(EstadoCotizacion.CANCELADA);
    }

    @Test
    void dadaConfirmada_cuandoSeConfirmaDeNuevo_entoncesFalla() {
        Cotizacion cotizacion = Cotizacion.crear(3, tarifaColor(), OrigenConteo.MANUAL);
        cotizacion.confirmar();

        assertThatThrownBy(cotizacion::confirmar).isInstanceOf(TransicionInvalidaException.class);
    }

    @Test
    void dadaCancelada_cuandoSeCancelaDeNuevo_entoncesFalla() {
        Cotizacion cotizacion = Cotizacion.crear(3, tarifaColor(), OrigenConteo.MANUAL);
        cotizacion.cancelar();

        assertThatThrownBy(cotizacion::cancelar).isInstanceOf(TransicionInvalidaException.class);
    }

    @Test
    void dadaCancelada_cuandoSeConfirma_entoncesFalla() {
        Cotizacion cotizacion = Cotizacion.crear(3, tarifaColor(), OrigenConteo.MANUAL);
        cotizacion.cancelar();

        assertThatThrownBy(cotizacion::confirmar).isInstanceOf(TransicionInvalidaException.class);
    }

    @Test
    void dadoConstructorCompleto_cuandoDatosInvalidos_entoncesFalla() {
        assertThatThrownBy(() -> new Cotizacion(1L, 0, TipoImpresion.COLOR, new BigDecimal("500"),
                new BigDecimal("0"), EstadoCotizacion.COTIZADA, OrigenConteo.MANUAL, Instant.now()))
                .isInstanceOf(PaginasInvalidasException.class);
        assertThatThrownBy(() -> new Cotizacion(1L, 2, null, new BigDecimal("500"),
                new BigDecimal("1000"), EstadoCotizacion.COTIZADA, OrigenConteo.MANUAL, Instant.now()))
                .isInstanceOf(PaginasInvalidasException.class);
        assertThatThrownBy(() -> new Cotizacion(1L, 2, TipoImpresion.COLOR, BigDecimal.ZERO,
                new BigDecimal("1000"), EstadoCotizacion.COTIZADA, OrigenConteo.MANUAL, Instant.now()))
                .isInstanceOf(PaginasInvalidasException.class);
    }

    @Test
    void dadoConstructorConIdYSinOrigen_cuandoSeRehidrata_entoncesTomaValoresPorDefecto() {
        Cotizacion cotizacion = new Cotizacion(7L, 4, TipoImpresion.COLOR, new BigDecimal("500"),
                new BigDecimal("2000"), EstadoCotizacion.COTIZADA, null, null);

        assertThat(cotizacion.getId()).isEqualTo(7L);
        assertThat(cotizacion.getOrigenConteo()).isEqualTo(OrigenConteo.MANUAL);
        assertThat(cotizacion.getCreadaEn()).isNotNull();

        cotizacion.asignarId(9L);
        assertThat(cotizacion.getId()).isEqualTo(9L);
    }
}
