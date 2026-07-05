package org.ups.bazarpapeleriaservice.application.port.in;

import java.math.BigDecimal;

import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.domain.model.TipoImpresion;

/**
 * Configura (crea o actualiza) la tarifa por hoja vigente de un tipo de impresión.
 */
public interface ConfigurarTarifaUseCase {

    Tarifa configurar(TipoImpresion tipo, BigDecimal valorPorHoja);
}
