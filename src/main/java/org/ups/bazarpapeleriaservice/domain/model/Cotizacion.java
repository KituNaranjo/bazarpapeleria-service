package org.ups.bazarpapeleriaservice.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

import org.ups.bazarpapeleriaservice.domain.exception.PaginasInvalidasException;
import org.ups.bazarpapeleriaservice.domain.exception.TransicionInvalidaException;

/**
 * Cotización: cálculo del precio de un trabajo previo a la impresión.
 *
 * <p>Reglas de negocio (spec FR-004, FR-006, FR-011, FR-012, FR-014):
 * <ul>
 *   <li>El número de páginas debe ser un entero positivo.</li>
 *   <li>El total es {@code numeroPaginas × valorPorHojaAplicado}, congelando la tarifa
 *       vigente al momento de crear (no retroactividad ante cambios posteriores).</li>
 *   <li>Se crea en estado {@code COTIZADA}; crear NO ejecuta impresión ni consume insumo.</li>
 *   <li>{@code confirmar()} y {@code cancelar()} solo son válidos desde {@code COTIZADA};
 *       {@code CONFIRMADA} y {@code CANCELADA} son estados terminales.</li>
 * </ul>
 */
public class Cotizacion {

    private Long id;
    private final int numeroPaginas;
    private final TipoImpresion tipoImpresion;
    private final BigDecimal valorPorHojaAplicado;
    private final BigDecimal total;
    private EstadoCotizacion estado;
    private final OrigenConteo origenConteo;
    private final Instant creadaEn;

    /**
     * Constructor completo, usado para rehidratar una cotización existente (p. ej., desde
     * persistencia). Valida las invariantes de negocio.
     */
    public Cotizacion(Long id, int numeroPaginas, TipoImpresion tipoImpresion,
                      BigDecimal valorPorHojaAplicado, BigDecimal total,
                      EstadoCotizacion estado, OrigenConteo origenConteo, Instant creadaEn) {
        if (numeroPaginas <= 0) {
            throw new PaginasInvalidasException("El número de páginas debe ser un entero positivo");
        }
        if (tipoImpresion == null) {
            throw new PaginasInvalidasException("El tipo de impresión es obligatorio");
        }
        if (valorPorHojaAplicado == null || valorPorHojaAplicado.signum() <= 0) {
            throw new PaginasInvalidasException("El valor por hoja aplicado debe ser mayor que cero");
        }
        this.id = id;
        this.numeroPaginas = numeroPaginas;
        this.tipoImpresion = tipoImpresion;
        this.valorPorHojaAplicado = valorPorHojaAplicado;
        this.total = total;
        this.estado = estado;
        this.origenConteo = origenConteo == null ? OrigenConteo.MANUAL : origenConteo;
        this.creadaEn = creadaEn == null ? Instant.now() : creadaEn;
    }

    /**
     * Crea una nueva cotización en estado COTIZADA a partir de una tarifa vigente,
     * congelando su valor por hoja y calculando el total. No ejecuta impresión.
     */
    public static Cotizacion crear(int numeroPaginas, Tarifa tarifa, OrigenConteo origenConteo) {
        if (numeroPaginas <= 0) {
            throw new PaginasInvalidasException("El número de páginas debe ser un entero positivo");
        }
        BigDecimal valor = tarifa.getValorPorHoja();
        BigDecimal total = valor.multiply(BigDecimal.valueOf(numeroPaginas));
        return new Cotizacion(null, numeroPaginas, tarifa.getTipo(), valor, total,
                EstadoCotizacion.COTIZADA, origenConteo, Instant.now());
    }

    /** Transición COTIZADA → CONFIRMADA. La impresión la ejecuta el caso de uso. */
    public void confirmar() {
        if (estado != EstadoCotizacion.COTIZADA) {
            throw new TransicionInvalidaException(
                    "Solo se puede confirmar una cotización en estado COTIZADA; estado actual: " + estado);
        }
        estado = EstadoCotizacion.CONFIRMADA;
    }

    /** Transición COTIZADA → CANCELADA. No ejecuta impresión ni consume insumo. */
    public void cancelar() {
        if (estado != EstadoCotizacion.COTIZADA) {
            throw new TransicionInvalidaException(
                    "Solo se puede cancelar una cotización en estado COTIZADA; estado actual: " + estado);
        }
        estado = EstadoCotizacion.CANCELADA;
    }

    public void asignarId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public int getNumeroPaginas() {
        return numeroPaginas;
    }

    public TipoImpresion getTipoImpresion() {
        return tipoImpresion;
    }

    public BigDecimal getValorPorHojaAplicado() {
        return valorPorHojaAplicado;
    }

    public BigDecimal getTotal() {
        return total;
    }

    public EstadoCotizacion getEstado() {
        return estado;
    }

    public OrigenConteo getOrigenConteo() {
        return origenConteo;
    }

    public Instant getCreadaEn() {
        return creadaEn;
    }
}
