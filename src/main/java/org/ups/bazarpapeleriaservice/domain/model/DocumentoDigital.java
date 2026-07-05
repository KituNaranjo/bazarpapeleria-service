package org.ups.bazarpapeleriaservice.domain.model;

/**
 * Documento digital recibido para contar sus páginas sin imprimirlo. Objeto de valor de
 * la frontera de aplicación: transporta el contenido y metadatos mínimos sin depender de
 * ningún framework de entrega (no usa MultipartFile ni HTTP).
 */
public final class DocumentoDigital {

    private final byte[] contenido;
    private final String nombreArchivo;
    private final String contentType;

    public DocumentoDigital(byte[] contenido, String nombreArchivo, String contentType) {
        this.contenido = contenido;
        this.nombreArchivo = nombreArchivo;
        this.contentType = contentType;
    }

    public byte[] getContenido() {
        return contenido;
    }

    public String getNombreArchivo() {
        return nombreArchivo;
    }

    public String getContentType() {
        return contentType;
    }
}
