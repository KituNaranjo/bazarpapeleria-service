package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.application.port.out.ImpresoraPort;
import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.exception.TransicionInvalidaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.EstadoCotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

class ConfirmarCotizacionServiceTest {

    private CotizacionRepositoryPort cotizacionRepository;
    private ImpresoraPort impresora;
    private ConfirmarCotizacionService service;

    @BeforeEach
    void setUp() {
        cotizacionRepository = mock(CotizacionRepositoryPort.class);
        impresora = mock(ImpresoraPort.class);
        service = new ConfirmarCotizacionService(cotizacionRepository, impresora);
        when(cotizacionRepository.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Cotizacion cotizada() {
        return new Cotizacion(1L, 3, TipoImpresion.COLOR, new BigDecimal("500.00"),
                new BigDecimal("1500.00"), EstadoCotizacion.COTIZADA, OrigenConteo.MANUAL, Instant.now());
    }

    @Test
    void dadaCotizada_cuandoSeConfirma_entoncesImprimeUnaVezYQuedaConfirmada() {
        when(cotizacionRepository.buscarPorId(1L)).thenReturn(Optional.of(cotizada()));

        Cotizacion resultado = service.confirmar(1L);

        assertThat(resultado.getEstado()).isEqualTo(EstadoCotizacion.CONFIRMADA);
        verify(impresora, times(1)).imprimir(any(Cotizacion.class));
        verify(cotizacionRepository).guardar(any(Cotizacion.class));
    }

    @Test
    void dadaInexistente_cuandoSeConfirma_entoncesFalla() {
        when(cotizacionRepository.buscarPorId(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.confirmar(99L))
                .isInstanceOf(CotizacionNoEncontradaException.class);
        verify(impresora, never()).imprimir(any());
    }

    @Test
    void dadaYaConfirmada_cuandoSeConfirma_entoncesFallaYNoImprime() {
        Cotizacion yaConfirmada = cotizada();
        yaConfirmada.confirmar();
        when(cotizacionRepository.buscarPorId(1L)).thenReturn(Optional.of(yaConfirmada));

        assertThatThrownBy(() -> service.confirmar(1L))
                .isInstanceOf(TransicionInvalidaException.class);
        verify(impresora, never()).imprimir(any());
    }
}
