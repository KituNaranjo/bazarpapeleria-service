package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.exception.TarifaInvalidaException;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

class ConfigurarTarifaServiceTest {

    private TarifaRepositoryPort tarifaRepository;
    private ConfigurarTarifaService service;

    @BeforeEach
    void setUp() {
        tarifaRepository = mock(TarifaRepositoryPort.class);
        service = new ConfigurarTarifaService(tarifaRepository);
        when(tarifaRepository.guardar(any(Tarifa.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));
    }

    @Test
    void dadoValorPositivo_cuandoSeConfigura_entoncesSeGuarda() {
        Tarifa tarifa = service.configurar(TipoImpresion.COLOR, new BigDecimal("0.30"));

        assertThat(tarifa.getValorPorHoja()).isEqualByComparingTo("0.30");
        verify(tarifaRepository).guardar(any(Tarifa.class));
    }

    @Test
    void dadoValorNoPositivo_cuandoSeConfigura_entoncesFallaSinGuardar() {
        assertThatThrownBy(() -> service.configurar(TipoImpresion.COLOR, BigDecimal.ZERO))
                .isInstanceOf(TarifaInvalidaException.class);
        verifyNoInteractions(tarifaRepository);
    }
}
