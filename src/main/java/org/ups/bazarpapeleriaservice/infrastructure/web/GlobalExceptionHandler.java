package org.ups.bazarpapeleriaservice.infrastructure.web;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import org.ups.bazarpapeleriaservice.domain.exception.CotizacionNoEncontradaException;
import org.ups.bazarpapeleriaservice.domain.exception.FormatoNoSoportadoException;
import org.ups.bazarpapeleriaservice.domain.exception.PaginasInvalidasException;
import org.ups.bazarpapeleriaservice.domain.exception.TarifaInvalidaException;
import org.ups.bazarpapeleriaservice.domain.exception.TarifaNoConfiguradaException;
import org.ups.bazarpapeleriaservice.domain.exception.TransicionInvalidaException;
import org.ups.bazarpapeleriaservice.model.Error;

/**
 * Traduce las excepciones de dominio y de validación al DTO {@link Error} del contrato,
 * con el código HTTP correspondiente. Vive en la capa web (infraestructura).
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({TarifaInvalidaException.class, PaginasInvalidasException.class})
    public ResponseEntity<Error> manejarSolicitudInvalida(RuntimeException ex) {
        return construir(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA", ex.getMessage());
    }

    @ExceptionHandler(TarifaNoConfiguradaException.class)
    public ResponseEntity<Error> manejarTarifaNoConfigurada(TarifaNoConfiguradaException ex) {
        return construir(HttpStatus.CONFLICT, "TARIFA_NO_CONFIGURADA", ex.getMessage());
    }

    @ExceptionHandler(TransicionInvalidaException.class)
    public ResponseEntity<Error> manejarTransicionInvalida(TransicionInvalidaException ex) {
        return construir(HttpStatus.CONFLICT, "TRANSICION_INVALIDA", ex.getMessage());
    }

    @ExceptionHandler(CotizacionNoEncontradaException.class)
    public ResponseEntity<Error> manejarNoEncontrada(CotizacionNoEncontradaException ex) {
        return construir(HttpStatus.NOT_FOUND, "COTIZACION_NO_ENCONTRADA", ex.getMessage());
    }

    @ExceptionHandler(FormatoNoSoportadoException.class)
    public ResponseEntity<Error> manejarFormatoNoSoportado(FormatoNoSoportadoException ex) {
        return construir(HttpStatus.UNPROCESSABLE_ENTITY, "FORMATO_NO_SOPORTADO", ex.getMessage());
    }

    @ExceptionHandler({MethodArgumentNotValidException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<Error> manejarValidacion(Exception ex) {
        return construir(HttpStatus.BAD_REQUEST, "SOLICITUD_INVALIDA",
                "La solicitud contiene datos inválidos: " + ex.getMessage());
    }

    private ResponseEntity<Error> construir(HttpStatus status, String codigo, String mensaje) {
        return ResponseEntity.status(status).body(new Error(codigo, mensaje));
    }
}
