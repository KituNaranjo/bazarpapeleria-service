package org.ups.bazarpapeleriaservice.infrastructure.web;

import java.util.List;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import org.ups.bazarpapeleriaservice.api.TarifasApi;
import org.ups.bazarpapeleriaservice.application.port.in.ConfigurarTarifaUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ConsultarTarifasUseCase;
import org.ups.bazarpapeleriaservice.domain.model.Tarifa;
import org.ups.bazarpapeleriaservice.model.TarifaRequest;
import org.ups.bazarpapeleriaservice.model.TipoImpresion;

/**
 * Adaptador de entrada REST para la configuración de tarifas. Implementa la interfaz
 * generada desde el contrato OpenAPI.
 */
@RestController
public class TarifasController implements TarifasApi {

    private final ConfigurarTarifaUseCase configurarTarifa;
    private final ConsultarTarifasUseCase consultarTarifas;

    public TarifasController(ConfigurarTarifaUseCase configurarTarifa,
                             ConsultarTarifasUseCase consultarTarifas) {
        this.configurarTarifa = configurarTarifa;
        this.consultarTarifas = consultarTarifas;
    }

    @Override
    public ResponseEntity<org.ups.bazarpapeleriaservice.model.Tarifa> configurarTarifa(
            TipoImpresion tipo, TarifaRequest tarifaRequest) {
        Tarifa tarifa = configurarTarifa.configurar(
                DtoMapper.aDominio(tipo),
                DtoMapper.aBigDecimal(tarifaRequest.getValorPorHoja()));
        return ResponseEntity.ok(DtoMapper.aDto(tarifa));
    }

    @Override
    public ResponseEntity<List<org.ups.bazarpapeleriaservice.model.Tarifa>> listarTarifas() {
        List<org.ups.bazarpapeleriaservice.model.Tarifa> tarifas = consultarTarifas.listar().stream()
                .map(DtoMapper::aDto)
                .toList();
        return ResponseEntity.ok(tarifas);
    }
}
