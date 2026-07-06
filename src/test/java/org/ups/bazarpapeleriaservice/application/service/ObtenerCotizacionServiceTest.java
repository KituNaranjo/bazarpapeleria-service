package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.domain.model.EstadoCotizacion;
import org.ups.bazarpapeleriaservice.domain.model.OrigenConteo;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

class ObtenerCotizacionServiceTest {

    private CotizacionRepositoryPort cotizacionRepository;
    private ObtenerCotizacionService service;

    @BeforeEach
    void setUp() {
        cotizacionRepository = mock(CotizacionRepositoryPort.class);
        service = new ObtenerCotizacionService(cotizacionRepository);
    }

    @Test
    void dadaExistente_cuandoSeObtiene_entoncesLaDevuelve() {
        Cotizacion cotizacion = new Cotizacion(3L, 2, TipoImpresion.COLOR, new BigDecimal("0.25"),
                new BigDecimal("0.50"), EstadoCotizacion.COTIZADA, OrigenConteo.MANUAL, Instant.now());
        when(cotizacionRepository.buscarPorId(3L)).thenReturn(Optional.of(cotizacion));

        assertThat(service.obtener(3L).getId()).isEqualTo(3L);
    }

    @Test
    void dadaInexistente_cuandoSeObtiene_entoncesFalla() {
        when(cotizacionRepository.buscarPorId(404L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.obtener(404L))
                .isInstanceOf(CotizacionNoEncontradaException.class);
    }
}
