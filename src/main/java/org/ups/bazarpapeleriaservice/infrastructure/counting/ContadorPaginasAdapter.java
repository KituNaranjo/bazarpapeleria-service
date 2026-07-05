package org.ups.bazarpapeleriaservice.infrastructure.counting;

import java.io.IOException;
import java.util.Locale;

import org.apache.pdfbox.Loader;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.springframework.stereotype.Component;

import org.ups.bazarpapeleriaservice.application.port.out.ContadorPaginasPort;
import org.ups.bazarpapeleriaservice.domain.exception.FormatoNoSoportadoException;
import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;

/**
 * Adaptador de conteo de páginas sin imprimir (research.md D3):
 * <ul>
 *   <li>PDF → número real de páginas (Apache PDFBox).</li>
 *   <li>Imagen → 1 página.</li>
 *   <li>Cualquier otro formato → {@link FormatoNoSoportadoException} (usar entrada manual).</li>
 * </ul>
 */
@Component
public class ContadorPaginasAdapter implements ContadorPaginasPort {

    @Override
    public int contarPaginas(DocumentoDigital documento) {
        byte[] contenido = documento.getContenido();
        if (contenido == null || contenido.length == 0) {
            throw new FormatoNoSoportadoException(
                    "El documento está vacío o no pudo leerse; ingrese el conteo manualmente");
        }
        if (esPdf(documento)) {
            return contarPdf(contenido);
        }
        if (esImagen(documento)) {
            return 1;
        }
        throw new FormatoNoSoportadoException(
                "Formato no soportado para conteo automático; ingrese el conteo manualmente");
    }

    private int contarPdf(byte[] contenido) {
        try (PDDocument documento = Loader.loadPDF(contenido)) {
            return documento.getNumberOfPages();
        } catch (IOException e) {
            throw new FormatoNoSoportadoException(
                    "No se pudo leer el PDF para contar sus páginas; ingrese el conteo manualmente");
        }
    }

    private boolean esPdf(DocumentoDigital documento) {
        String contentType = normalizar(documento.getContentType());
        if (contentType.contains("application/pdf")) {
            return true;
        }
        if (tieneExtension(documento, ".pdf")) {
            return true;
        }
        byte[] c = documento.getContenido();
        return c.length >= 4 && c[0] == '%' && c[1] == 'P' && c[2] == 'D' && c[3] == 'F';
    }

    private boolean esImagen(DocumentoDigital documento) {
        String contentType = normalizar(documento.getContentType());
        if (contentType.startsWith("image/")) {
            return true;
        }
        return tieneExtension(documento, ".png", ".jpg", ".jpeg", ".gif", ".bmp", ".tif", ".tiff", ".webp");
    }

    private boolean tieneExtension(DocumentoDigital documento, String... extensiones) {
        String nombre = normalizar(documento.getNombreArchivo());
        for (String ext : extensiones) {
            if (nombre.endsWith(ext)) {
                return true;
            }
        }
        return false;
    }

    private String normalizar(String valor) {
        return valor == null ? "" : valor.toLowerCase(Locale.ROOT);
    }
}
