package org.ups.bazarpapeleriaservice.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.ups.bazarpapeleriaservice.application.port.in.CancelarCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ConfigurarTarifaUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ConfirmarCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ConsultarTarifasUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ContarPaginasUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.CrearCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.in.ObtenerCotizacionUseCase;
import org.ups.bazarpapeleriaservice.application.port.out.ContadorPaginasPort;
import org.ups.bazarpapeleriaservice.application.port.out.CotizacionRepositoryPort;
import org.ups.bazarpapeleriaservice.application.port.out.ImpresoraPort;
import org.ups.bazarpapeleriaservice.application.port.out.TarifaRepositoryPort;
import org.ups.bazarpapeleriaservice.application.service.CancelarCotizacionService;
import org.ups.bazarpapeleriaservice.application.service.ConfigurarTarifaService;
import org.ups.bazarpapeleriaservice.application.service.ConfirmarCotizacionService;
import org.ups.bazarpapeleriaservice.application.service.ConsultarTarifasService;
import org.ups.bazarpapeleriaservice.application.service.ContarPaginasService;
import org.ups.bazarpapeleriaservice.application.service.CrearCotizacionService;
import org.ups.bazarpapeleriaservice.application.service.ObtenerCotizacionService;

/**
 * Cablea los casos de uso (capa de aplicación) como beans, inyectando los puertos de
 * salida implementados por los adaptadores de infraestructura. Mantiene la capa de
 * aplicación libre de anotaciones de framework (Principio I - Arquitectura Limpia).
 */
@Configuration
public class UseCaseConfig {

    @Bean
    public ConfigurarTarifaUseCase configurarTarifaUseCase(TarifaRepositoryPort tarifaRepository) {
        return new ConfigurarTarifaService(tarifaRepository);
    }

    @Bean
    public ConsultarTarifasUseCase consultarTarifasUseCase(TarifaRepositoryPort tarifaRepository) {
        return new ConsultarTarifasService(tarifaRepository);
    }

    @Bean
    public CrearCotizacionUseCase crearCotizacionUseCase(TarifaRepositoryPort tarifaRepository,
                                                         CotizacionRepositoryPort cotizacionRepository) {
        return new CrearCotizacionService(tarifaRepository, cotizacionRepository);
    }

    @Bean
    public ConfirmarCotizacionUseCase confirmarCotizacionUseCase(CotizacionRepositoryPort cotizacionRepository,
                                                                 ImpresoraPort impresora) {
        return new ConfirmarCotizacionService(cotizacionRepository, impresora);
    }

    @Bean
    public CancelarCotizacionUseCase cancelarCotizacionUseCase(CotizacionRepositoryPort cotizacionRepository) {
        return new CancelarCotizacionService(cotizacionRepository);
    }

    @Bean
    public ObtenerCotizacionUseCase obtenerCotizacionUseCase(CotizacionRepositoryPort cotizacionRepository) {
        return new ObtenerCotizacionService(cotizacionRepository);
    }

    @Bean
    public ContarPaginasUseCase contarPaginasUseCase(ContadorPaginasPort contadorPaginas) {
        return new ContarPaginasService(contadorPaginas);
    }
}
