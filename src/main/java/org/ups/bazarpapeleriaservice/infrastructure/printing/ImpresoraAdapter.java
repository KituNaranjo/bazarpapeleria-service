package org.ups.bazarpapeleriaservice.infrastructure.printing;

import java.util.logging.Logger;

import org.springframework.stereotype.Component;

import org.ups.bazarpapeleriaservice.application.port.out.ImpresoraPort;
import org.ups.bazarpapeleriaservice.domain.model.Cotizacion;

/**
 * Adaptador mínimo de impresión (v1). El driver físico de impresión está fuera del alcance
 * de esta feature; aquí se registra la ejecución del trabajo confirmado. Se invoca solo al
 * confirmar una cotización, nunca al cotizar o cancelar (FR-006/FR-008).
 */
@Component
public class ImpresoraAdapter implements ImpresoraPort {

    private static final Logger LOG = Logger.getLogger(ImpresoraAdapter.class.getName());

    @Override
    public void imprimir(Cotizacion cotizacion) {
        LOG.info(() -> "Ejecutando impresión del trabajo cotización id=" + cotizacion.getId()
                + " (" + cotizacion.getNumeroPaginas() + " páginas, " + cotizacion.getTipoImpresion()
                + ", total=" + cotizacion.getTotal() + ").");
    }
}
