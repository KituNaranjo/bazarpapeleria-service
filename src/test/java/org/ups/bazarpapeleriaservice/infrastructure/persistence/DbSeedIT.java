package org.ups.bazarpapeleriaservice.infrastructure.persistence;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Prueba de integración de arranque: verifica que db/schema.sql y db/data.sql cargan y que
 * las tarifas por defecto quedan precargadas (research.md D9).
 */
@SpringBootTest
class DbSeedIT {

    @Autowired
    private TarifaSpringRepository tarifaRepository;

    @Test
    void dadoElArranque_cuandoSeConsultaLaBase_entoncesLasTarifasPorDefectoEstanPrecargadas() {
        assertThat(tarifaRepository.count()).isEqualTo(2);
        assertThat(tarifaRepository.findById(TipoImpresion.BLANCO_NEGRO))
                .isPresent()
                .get()
                .satisfies(t -> assertThat(t.getValorPorHoja()).isEqualByComparingTo("100.00"));
        assertThat(tarifaRepository.findById(TipoImpresion.COLOR))
                .isPresent()
                .get()
                .satisfies(t -> assertThat(t.getValorPorHoja()).isEqualByComparingTo("500.00"));
    }
}
