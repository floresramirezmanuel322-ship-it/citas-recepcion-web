package pe.edu.senati.citas_recepcion_web.config;

import org.springframework.boot.web.servlet.FilterRegistrationBean;
import org.springframework.boot.web.servlet.ServletRegistrationBean;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import pe.edu.senati.citas_recepcion_web.filtro.LogFiltro;
import pe.edu.senati.citas_recepcion_web.servlet.RecepcionistaServlet;

@Configuration
public class ServletConfig {
    @Bean
    ServletRegistrationBean<RecepcionistaServlet> recepcionistaServletRegistration() {
        return new ServletRegistrationBean<>(new RecepcionistaServlet(), "/api/recepcionistas/*");
    }

    @Bean
    FilterRegistrationBean<LogFiltro> logFiltroRegistration() {
        FilterRegistrationBean<LogFiltro> registration = new FilterRegistrationBean<>();
        registration.setFilter(new LogFiltro());
        registration.addUrlPatterns("/api/*");
        registration.setName("logFiltro");
        return registration;
    }
}
