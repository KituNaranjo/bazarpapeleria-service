package org.ups.bazarpapeleriaservice.application.service;

import java.math.BigDecimal;

import org.ups.bazarpapeleriaservice.application.port.in.ConfigurarTarifaUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Configura la tarifa vigente de un tipo. La validación de valor &gt; 0 la impone el
 * propio dominio ({@link Tarifa}); un cambio se refleja en las cotizaciones siguientes.
 */
public class ConfigurarTarifaService implements ConfigurarTarifaUseCase {

    private final TarifaRepositoryPort tarifaRepository;

    public ConfigurarTarifaService(TarifaRepositoryPort tarifaRepository) {
        this.tarifaRepository = tarifaRepository;
    }

    @Override
    public Tarifa configurar(TipoImpresion tipo, BigDecimal valorPorHoja) {
        Tarifa tarifa = new Tarifa(tipo, valorPorHoja);
        return tarifaRepository.guardar(tarifa);
    }
}
