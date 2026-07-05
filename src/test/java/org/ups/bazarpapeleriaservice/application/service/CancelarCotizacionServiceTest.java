package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.exception.TransicionInvalidaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.EstadoCotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

class CancelarCotizacionServiceTest {

    private CotizacionRepositoryPort cotizacionRepository;
    private CancelarCotizacionService service;

    @BeforeEach
    void setUp() {
        cotizacionRepository = mock(CotizacionRepositoryPort.class);
        service = new CancelarCotizacionService(cotizacionRepository);
        when(cotizacionRepository.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Cotizacion cotizada() {
        return new Cotizacion(2L, 5, TipoImpresion.COLOR, new BigDecimal("500.00"),
                new BigDecimal("2500.00"), EstadoCotizacion.COTIZADA, OrigenConteo.MANUAL, Instant.now());
    }

    @Test
    void dadaCotizada_cuandoSeCancela_entoncesQuedaCancelada() {
        when(cotizacionRepository.buscarPorId(2L)).thenReturn(Optional.of(cotizada()));

        Cotizacion resultado = service.cancelar(2L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoCotizacion.CANCELADA);
    }

    @Test
    void dadaInexistente_cuandoSeCancela_entoncesFalla() {
        when(cotizacionRepository.buscarPorId(50L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.cancelar(50L))
                .isInstanceOf(CotizacionNoEncontradaException.class);
    }

    @Test
    void dadaYaCancelada_cuandoSeCancela_entoncesFalla() {
        Cotizacion yaCancelada = cotizada();
        yaCancelada.cancelar();
        when(cotizacionRepository.buscarPorId(2L)).thenReturn(Optional.of(yaCancelada));

        assertThatThrownBy(() -> service.cancelar(2L))
                .isInstanceOf(TransicionInvalidaException.class);
    }
}
