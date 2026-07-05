package org.ups.bazarpapeleriaservice.infrastructure;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

/**
 * Prueba funcional E2E del flujo US1 (quickstart escenarios 2, 3, 4, 5, 8) sobre la API.
 * Usa las tarifas precargadas (db/data.sql). {@code @Transactional} aísla los cambios.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class CotizacionFlujoE2ETest {

    @Autowired
    private MockMvc mockMvc;

    private long crearCotizacion(int paginas, String tipo) throws Exception {
        String body = "{\"numeroPaginas\":" + paginas + ",\"tipoImpresion\":\"" + tipo
                + "\",\"origenConteo\":\"MANUAL\"}";
        String json = mockMvc.perform(post("/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON).content(body))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("COTIZADA"))
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(json, "$.id");
        return id.longValue();
    }

    @Test
    void dadoConteoManual_cuandoSeCotizaBn_entoncesMuestraElTotalSinImprimir() throws Exception {
        mockMvc.perform(post("/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPaginas\":10,\"tipoImpresion\":\"BLANCO_NEGRO\",\"origenConteo\":\"MANUAL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(1000.0))
                .andExpect(jsonPath("$.estado").value("COTIZADA"));
    }

    @Test
    void dadaUnaHojaColor_cuandoSeCotiza_entoncesReflejaCostoReal() throws Exception {
        mockMvc.perform(post("/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPaginas\":1,\"tipoImpresion\":\"COLOR\",\"origenConteo\":\"MANUAL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(500.0));
    }

    @Test
    void dadaCotizacion_cuandoSeConfirma_entoncesQuedaConfirmadaYReconfirmarFalla() throws Exception {
        long id = crearCotizacion(5, "BLANCO_NEGRO");

        mockMvc.perform(post("/cotizaciones/" + id + "/confirmacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CONFIRMADA"));

        mockMvc.perform(post("/cotizaciones/" + id + "/confirmacion"))
                .andExpect(status().isConflict());
    }

    @Test
    void dadaCotizacion_cuandoSeCancela_entoncesNoImprimeYConfirmarFalla() throws Exception {
        long id = crearCotizacion(4, "COLOR");

        mockMvc.perform(post("/cotizaciones/" + id + "/cancelacion"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("CANCELADA"));

        mockMvc.perform(post("/cotizaciones/" + id + "/confirmacion"))
                .andExpect(status().isConflict());
    }

    @Test
    void dadoNumeroPaginasCero_cuandoSeCotiza_entoncesRespondeBadRequest() throws Exception {
        mockMvc.perform(post("/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPaginas\":0,\"tipoImpresion\":\"COLOR\",\"origenConteo\":\"MANUAL\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void dadoIdInexistente_cuandoSeConsulta_entoncesRespondeNotFound() throws Exception {
        mockMvc.perform(get("/cotizaciones/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.codigo").value("COTIZACION_NO_ENCONTRADA"));
    }

    @Test
    void dadaCotizacionCreada_cuandoSeConsulta_entoncesSeDevuelveIgual() throws Exception {
        long id = crearCotizacion(2, "COLOR");

        mockMvc.perform(get("/cotizaciones/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value((int) id))
                .andExpect(jsonPath("$.total").value(1000.0));
    }
}
