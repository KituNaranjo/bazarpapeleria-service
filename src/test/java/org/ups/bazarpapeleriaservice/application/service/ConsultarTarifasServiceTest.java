package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

class ConsultarTarifasServiceTest {

    @Test
    void dadasTarifasVigentes_cuandoSeListan_entoncesSeDevuelven() {
        TarifaRepositoryPort tarifaRepository = mock(TarifaRepositoryPort.class);
        when(tarifaRepository.listar()).thenReturn(List.of(
                new Tarifa(TipoImpresion.BLANCO_NEGRO, new BigDecimal("0.10")),
                new Tarifa(TipoImpresion.COLOR, new BigDecimal("0.25"))));
        ConsultarTarifasService service = new ConsultarTarifasService(tarifaRepository);

        List<Tarifa> tarifas = service.listar();

        assertThat(tarifas).hasSize(2);
    }
}
