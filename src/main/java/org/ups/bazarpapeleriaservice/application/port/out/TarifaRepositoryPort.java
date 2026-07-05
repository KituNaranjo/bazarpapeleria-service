package org.ups.bazarpapeleriaservice.application.port.out;

import java.util.List;
import java.util.Optional;

import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Puerto de salida para persistir y consultar tarifas vigentes por tipo de impresión.
 */
public interface TarifaRepositoryPort {

    Optional<Tarifa> buscarPorTipo(TipoImpresion tipo);

    Tarifa guardar(Tarifa tarifa);

    List<Tarifa> listar();
}
