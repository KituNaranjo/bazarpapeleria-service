package org.ups.bazarpapeleriaservice.application.port.in;

import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;

/**
 * Cuenta las páginas de un documento digital sin imprimirlo (FR-001). Para formatos no
 * soportados lanza {@link org.ups.bazarpapeleriaservice.domain.exception.FormatoNoSoportadoException}.
 */
public interface ContarPaginasUseCase {

    int contar(DocumentoDigital documento);
}
