package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.PaginasInvalidasException;
import org.ups.bazarpapeleriaservice.domain.exception.TarifaNoConfiguradaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.EstadoCotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

class CrearCotizacionServiceTest {

    private TarifaRepositoryPort tarifaRepository;
    private CotizacionRepositoryPort cotizacionRepository;
    private CrearCotizacionService service;

    @BeforeEach
    void setUp() {
        tarifaRepository = mock(TarifaRepositoryPort.class);
        cotizacionRepository = mock(CotizacionRepositoryPort.class);
        service = new CrearCotizacionService(tarifaRepository, cotizacionRepository);
        when(cotizacionRepository.guardar(any(Cotizacion.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void dadaTarifaVigente_cuandoSeCrea_entoncesTotalEsPaginasPorTarifaYEstadoCotizada() {
        when(tarifaRepository.buscarPorTipo(TipoImpresion.BLANCO_NEGRO))
                .thenReturn(Optional.of(new Tarifa(TipoImpresion.BLANCO_NEGRO, new BigDecimal("100.00"))));

        Cotizacion cotizacion = service.crear(10, TipoImpresion.BLANCO_NEGRO, OrigenConteo.MANUAL);

        assertThat(cotizacion.getTotal()).isEqualByComparingTo("1000.00");
        assertThat(cotizacion.getEstado()).isEqualTo(EstadoCotizacion.COTIZADA);
        verify(cotizacionRepository).guardar(any(Cotizacion.class));
    }

    @Test
    void dadaSinTarifa_cuandoSeCrea_entoncesFallaConTarifaNoConfigurada() {
        when(tarifaRepository.buscarPorTipo(TipoImpresion.COLOR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.crear(5, TipoImpresion.COLOR, OrigenConteo.MANUAL))
                .isInstanceOf(TarifaNoConfiguradaException.class);
        verifyNoInteractions(cotizacionRepository);
    }

    @Test
    void dadoNumeroPaginasNoPositivo_cuandoSeCrea_entoncesFallaSinConsultarTarifa() {
        assertThatThrownBy(() -> service.crear(0, TipoImpresion.COLOR, OrigenConteo.MANUAL))
                .isInstanceOf(PaginasInvalidasException.class);
        verify(tarifaRepository, never()).buscarPorTipo(any());
        verifyNoInteractions(cotizacionRepository);
    }
}
