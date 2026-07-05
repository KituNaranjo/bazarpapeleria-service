package org.ups.bazarpapeleriaservice.application.port.in;

import java.util.List;

import org.ups.bazarpapeleriaservice.domain.model.Tarifa;

/**
 * Lista las tarifas vigentes por tipo de impresión.
 */
public interface ConsultarTarifasUseCase {

    List<Tarifa> listar();
}
