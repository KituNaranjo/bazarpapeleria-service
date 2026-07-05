package org.ups.bazarpapeleriaservice.infrastructure;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

import javax.imageio.ImageIO;

import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

/**
 * Prueba funcional E2E del flujo US3 (quickstart escenario 6): conteo de páginas sin
 * imprimir para PDF e imagen, y respuesta 422 para formatos no soportados.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ConteoPaginasE2ETest {

    @Autowired
    private MockMvc mockMvc;

    private static byte[] pdf(int paginas) throws IOException {
        try (PDDocument documento = new PDDocument(); ByteArrayOutputStream salida = new ByteArrayOutputStream()) {
            for (int i = 0; i < paginas; i++) {
                documento.addPage(new PDPage());
            }
            documento.save(salida);
            return salida.toByteArray();
        }
    }

    private static byte[] png() throws IOException {
        BufferedImage imagen = new BufferedImage(8, 8, BufferedImage.TYPE_INT_RGB);
        ByteArrayOutputStream salida = new ByteArrayOutputStream();
        ImageIO.write(imagen, "png", salida);
        return salida.toByteArray();
    }

    @Test
    void dadoUnPdf_cuandoSeCuenta_entoncesDevuelveElNumeroDePaginasSinImprimir() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "documento.pdf", "application/pdf", pdf(3));

        mockMvc.perform(multipart("/documentos/conteo").file(archivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroPaginas").value(3))
                .andExpect(jsonPath("$.origenConteo").value("AUTOMATICO"));
    }

    @Test
    void dadaUnaImagen_cuandoSeCuenta_entoncesDevuelveUnaPagina() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "foto.png", "image/png", png());

        mockMvc.perform(multipart("/documentos/conteo").file(archivo))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.numeroPaginas").value(1));
    }

    @Test
    void dadoUnFormatoNoSoportado_cuandoSeCuenta_entoncesRespondeUnprocessableEntity() throws Exception {
        MockMultipartFile archivo = new MockMultipartFile("archivo", "notas.txt", "text/plain",
                "contenido".getBytes(StandardCharsets.UTF_8));

        mockMvc.perform(multipart("/documentos/conteo").file(archivo))
                .andExpect(status().isUnprocessableEntity())
                .andExpect(jsonPath("$.codigo").value("FORMATO_NO_SOPORTADO"));
    }
}
