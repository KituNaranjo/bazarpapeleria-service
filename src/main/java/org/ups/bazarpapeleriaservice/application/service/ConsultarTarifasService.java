package org.ups.bazarpapeleriaservice.application.service;

import java.util.List;

import org.ups.bazarpapeleriaservice.application.port.in.ConsultarTarifasUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;

/**
 * Lista las tarifas vigentes.
 */
public class ConsultarTarifasService implements ConsultarTarifasUseCase {

    private final TarifaRepositoryPort tarifaRepository;

    public ConsultarTarifasService(TarifaRepositoryPort tarifaRepository) {
        this.tarifaRepository = tarifaRepository;
    }

    @Override
    public List<Tarifa> listar() {
        return tarifaRepository.listar();
    }
}
