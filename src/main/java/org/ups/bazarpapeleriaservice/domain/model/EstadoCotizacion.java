package org.ups.bazarpapeleriaservice.domain.model;

/**
 * Estado del ciclo de vida de una cotización.
 * COTIZADA es el único estado no terminal; CONFIRMADA y CANCELADA son terminales.
 */
public enum EstadoCotizacion {
    COTIZADA,
    CONFIRMADA,
    CANCELADA
}
