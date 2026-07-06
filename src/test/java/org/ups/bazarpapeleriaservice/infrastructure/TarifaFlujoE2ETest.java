package org.ups.bazarpapeleriaservice.infrastructure;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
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
 * Prueba funcional E2E del flujo US2 (quickstart escenarios 1 y 7): configurar tarifas,
 * reflejo inmediato (SC-004) y no-retroactividad (FR-011). {@code @Transactional} aísla los
 * cambios de tarifa para no afectar a otras pruebas.
 */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TarifaFlujoE2ETest {

    @Autowired
    private MockMvc mockMvc;

    private long crearCotizacionColor() throws Exception {
        String json = mockMvc.perform(post("/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPaginas\":1,\"tipoImpresion\":\"COLOR\",\"origenConteo\":\"MANUAL\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        Number id = JsonPath.read(json, "$.id");
        return id.longValue();
    }

    @Test
    void dadoElArranque_cuandoSeListan_entoncesEstanLasTarifasPrecargadas() throws Exception {
        mockMvc.perform(get("/tarifas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2));
    }

    @Test
    void dadaTarifaActualizada_cuandoSeCotiza_entoncesUsaElNuevoValorDeInmediato() throws Exception {
        mockMvc.perform(put("/tarifas/COLOR")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"valorPorHoja\":0.50}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.valorPorHoja").value(0.50));

        mockMvc.perform(post("/cotizaciones")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"numeroPaginas\":1,\"tipoImpresion\":\"COLOR\",\"origenConteo\":\"MANUAL\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.total").value(0.50));
    }

    @Test
    void dadaCotizacionPrevia_cuandoCambiaLaTarifa_entoncesNoEsRetroactiva() throws Exception {
        mockMvc.perform(put("/tarifas/COLOR")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"valorPorHoja\":0.75}"))
                .andExpect(status().isOk());
        long id = crearCotizacionColor();

        mockMvc.perform(put("/tarifas/COLOR")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"valorPorHoja\":1.00}"))
                .andExpect(status().isOk());

        mockMvc.perform(get("/cotizaciones/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(0.75))
                .andExpect(jsonPath("$.valorPorHojaAplicado").value(0.75));
    }

    @Test
    void dadoValorNoPositivo_cuandoSeConfiguraTarifa_entoncesRespondeBadRequest() throws Exception {
        mockMvc.perform(put("/tarifas/BLANCO_NEGRO")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"valorPorHoja\":0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }

    @Test
    void dadoTipoDeImpresionInvalido_cuandoSeConfiguraTarifa_entoncesRespondeBadRequest() throws Exception {
        mockMvc.perform(put("/tarifas/INEXISTENTE")
                        .contentType(MediaType.APPLICATION_JSON).content("{\"valorPorHoja\":0.10}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.codigo").value("SOLICITUD_INVALIDA"));
    }
}
