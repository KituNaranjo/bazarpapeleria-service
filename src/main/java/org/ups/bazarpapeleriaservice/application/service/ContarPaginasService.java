package org.ups.bazarpapeleriaservice.application.service;

import org.ups.bazarpapeleriaservice.application.port.in.ContarPaginasUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.ContadorPaginasPort;
import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;

/**
 * Delega el conteo de páginas al puerto de conteo. El adaptador soporta PDF e imagen; para
 * otros formatos lanza FormatoNoSoportadoException (el flujo recurre a la entrada manual).
 */
public class ContarPaginasService implements ContarPaginasUseCase {

    private final ContadorPaginasPort contadorPaginas;

    public ContarPaginasService(ContadorPaginasPort contadorPaginas) {
        this.contadorPaginas = contadorPaginas;
    }

    @Override
    public int contar(DocumentoDigital documento) {
        return contadorPaginas.contarPaginas(documento);
    }
}
