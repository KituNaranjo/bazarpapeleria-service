package org.ups.bazarpapeleriaservice.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;

import org.ups.bazarpapeleriaservice.api.CotizacionesApi;
import org.ups.bazarpapeleriaservice.application.port.in.CancelarCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ConfirmarCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.CrearCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ObtenerCotizacionUseCase;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;
import org.ups.bazarpapeleriaservice.model.CotizacionRequest;

/**
 * Adaptador de entrada REST para cotizaciones. Implementa la interfaz generada desde el
 * contrato OpenAPI (API-First) y delega en los casos de uso.
 */
@RestController
public class CotizacionesController implements CotizacionesApi {

    private final CrearCotizacionUseCase crearCotizacion;
    private final ConfirmarCotizacionUseCase confirmarCotizacion;
    private final CancelarCotizacionUseCase cancelarCotizacion;
    private final ObtenerCotizacionUseCase obtenerCotizacion;

    public CotizacionesController(CrearCotizacionUseCase crearCotizacion,
                                  ConfirmarCotizacionUseCase confirmarCotizacion,
                                  CancelarCotizacionUseCase cancelarCotizacion,
                                  ObtenerCotizacionUseCase obtenerCotizacion) {
        this.crearCotizacion = crearCotizacion;
        this.confirmarCotizacion = confirmarCotizacion;
        this.cancelarCotizacion = cancelarCotizacion;
        this.obtenerCotizacion = obtenerCotizacion;
    }

    @Override
    public ResponseEntity<org.ups.bazarpapeleriaservice.model.Cotizacion> crearCotizacion(
            CotizacionRequest cotizacionRequest) {
        Cotizacion cotizacion = crearCotizacion.crear(
                cotizacionRequest.getNumeroPaginas(),
                DtoMapper.aDominio(cotizacionRequest.getTipoImpresion()),
                DtoMapper.aDominioOrigen(cotizacionRequest.getOrigenConteo()));
        return ResponseEntity.status(HttpStatus.CREATED).body(DtoMapper.aDto(cotizacion));
    }

    @Override
    public ResponseEntity<org.ups.bazarpapeleriaservice.model.Cotizacion> obtenerCotizacion(Long id) {
        return ResponseEntity.ok(DtoMapper.aDto(obtenerCotizacion.obtener(id)));
    }

    @Override
    public ResponseEntity<org.ups.bazarpapeleriaservice.model.Cotizacion> confirmarCotizacion(Long id) {
        return ResponseEntity.ok(DtoMapper.aDto(confirmarCotizacion.confirmar(id)));
    }

    @Override
    public ResponseEntity<org.ups.bazarpapeleriaservice.model.Cotizacion> cancelarCotizacion(Long id) {
        return ResponseEntity.ok(DtoMapper.aDto(cancelarCotizacion.cancelar(id)));
    }
}
