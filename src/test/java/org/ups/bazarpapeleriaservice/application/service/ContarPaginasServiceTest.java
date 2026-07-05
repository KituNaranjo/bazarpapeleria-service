package org.ups.bazarpapeleriaservice.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;

import org.ups.bazarpapeleriaservice.application.port.out.ContadorPaginasPort;
import org.ups.bazarpapeleriaservice.domain.model.DocumentoDigital;

class ContarPaginasServiceTest {

    @Test
    void dadoDocumento_cuandoSeCuenta_entoncesDelegaEnElPuerto() {
        ContadorPaginasPort contador = mock(ContadorPaginasPort.class);
        when(contador.contarPaginas(any(DocumentoDigital.class))).thenReturn(12);
        ContarPaginasService service = new ContarPaginasService(contador);

        int paginas = service.contar(new DocumentoDigital(new byte[]{1}, "doc.pdf", "application/pdf"));

        assertThat(paginas).isEqualTo(12);
    }
}
