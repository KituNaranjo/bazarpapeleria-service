package org.ups.bazarpapeleriaservice.application.port.out;

import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;

/**
 * Puerto de salida para contar las páginas de un documento digital sin imprimirlo.
 * Implementaciones soportan PDF e imagen; para formatos no soportados DEBEN lanzar
 * {@link org.ups.bazarpapeleriaservice.domain.exception.FormatoNoSoportadoException}.
 */
public interface ContadorPaginasPort {

    int contarPaginas(DocumentoDigital documento);
}
