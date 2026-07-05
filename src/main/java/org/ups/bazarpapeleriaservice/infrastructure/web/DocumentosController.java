package org.ups.bazarpapeleriaservice.infrastructure.web;

import java.io.IOException;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import org.ups.bazarpapeleriaservice.api.DocumentosApi;
import org.ups.bazarpapeleriaservice.application.port.in.ContarPaginasUseCase;
import org.ups.bazarpapeleriaservice.domain.exception.FormatoNoSoportadoException;
import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;
import org.ups.bazarpapeleriaservice.model.ConteoPaginas;
import org.ups.bazarpapeleriaservice.model.OrigenConteo;

/**
 * Adaptador de entrada REST para el conteo de páginas sin imprimir. Traduce el archivo
 * recibido a un objeto de valor de dominio y delega en el caso de uso.
 */
@RestController
public class DocumentosController implements DocumentosApi {

    private final ContarPaginasUseCase contarPaginas;

    public DocumentosController(ContarPaginasUseCase contarPaginas) {
        this.contarPaginas = contarPaginas;
    }

    @Override
    public ResponseEntity<ConteoPaginas> contarPaginas(MultipartFile archivo) {
        DocumentoDigital documento = aDocumento(archivo);
        int numeroPaginas = contarPaginas.contar(documento);
        return ResponseEntity.ok(new ConteoPaginas(numeroPaginas, OrigenConteo.AUTOMATICO));
    }

    private DocumentoDigital aDocumento(MultipartFile archivo) {
        try {
            return new DocumentoDigital(
                    archivo.getBytes(),
                    archivo.getOriginalFilename(),
                    archivo.getContentType());
        } catch (IOException e) {
            throw new FormatoNoSoportadoException(
                    "No se pudo leer el archivo recibido; ingrese el conteo manualmente");
        }
    }
}
