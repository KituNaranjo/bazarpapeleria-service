package org.ups.bazarpapeleriaservice.infrastructure.counting;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.domain.exception.FormatoNoSoportadoException;
import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;

class ContadorPaginasAdapterTest {

    private final ContadorPaginasAdapter adapter = new ContadorPaginasAdapter();

    private static byte[] pdfConPaginas(int paginas) throws IOException {
        try (PDDocument documento = new PDDocument(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            for (int i = 0; i < paginas; i++) {
                documento.addPage(new PDPage());
            }
            documento.save(salida);
            return salida.toByteArray();
        }
    }

    @Test
    void dadoPdfPorContentType_cuandoSeCuenta_entoncesDevuelveNumeroDePaginas() throws IOException {
        byte[] pdf = pdfConPaginas(3);

        int paginas = adapter.contarPaginas(new DocumentoDigital(pdf, "documento.pdf", "application/pdf"));

        assertThat(paginas).isEqualTo(3);
    }

    @Test
    void dadoPdfSoloPorCabecera_cuandoSeCuenta_entoncesDevuelveNumeroDePaginas() throws IOException {
        byte[] pdf = pdfConPaginas(2);

        int paginas = adapter.contarPaginas(new DocumentoDigital(pdf, null, null));

        assertThat(paginas).isEqualTo(2);
    }

    @Test
    void dadaImagenPorContentType_cuandoSeCuenta_entoncesDevuelveUna() {
        int paginas = adapter.contarPaginas(new DocumentoDigital(new byte[]{9, 9}, "foto", "image/png"));

        assertThat(paginas).isEqualTo(1);
    }

    @Test
    void dadaImagenPorExtension_cuandoSeCuenta_entoncesDevuelveUna() {
        int paginas = adapter.contarPaginas(new DocumentoDigital(new byte[]{9}, "foto.JPG", "application/octet-stream"));

        assertThat(paginas).isEqualTo(1);
    }

    @Test
    void dadoFormatoNoSoportado_cuandoSeCuenta_entoncesFalla() {
        DocumentoDigital docx = new DocumentoDigital("texto".getBytes(StandardCharsets.UTF_8),
                "notas.docx", "application/vnd.openxmlformats-officedocument.wordprocessingml.document");

        assertThatThrownBy(() -> adapter.contarPaginas(docx))
                .isInstanceOf(FormatoNoSoportadoException.class);
    }

    @Test
    void dadoContenidoVacio_cuandoSeCuenta_entoncesFalla() {
        assertThatThrownBy(() -> adapter.contarPaginas(new DocumentoDigital(new byte[0], "x.pdf", "application/pdf")))
                .isInstanceOf(FormatoNoSoportadoException.class);
    }

    @Test
    void dadoPdfCorrupto_cuandoSeCuenta_entoncesFalla() {
        byte[] corrupto = "%PDF-basura-no-valida".getBytes(StandardCharsets.UTF_8);

        assertThatThrownBy(() -> adapter.contarPaginas(new DocumentoDigital(corrupto, "roto.pdf", "application/pdf")))
                .isInstanceOf(FormatoNoSoportadoException.class);
    }
}
