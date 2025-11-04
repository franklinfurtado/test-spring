package com.catequese.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.servers.Server;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Configuração do Swagger/OpenAPI para documentação da API.
 * 
 * @author Sistema Catequese
 */
@Configuration
public class SwaggerConfig {

    @Value("${server.port:8080}")
    private String serverPort;

    @Value("${server.servlet.context-path:}")
    private String contextPath;

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Sistema de Gestão de Catequese - API")
                        .description("API REST para gestão completa de centros de catequese, " +
                                   "incluindo matrículas, turmas, sacramentos e relatórios. " +
                                   "Suporta paginação, filtros avançados e cache Redis.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Equipa de Desenvolvimento")
                                .email("dev@catequese.pt")
                                .url("https://github.com/catequese/gestao-catequese"))
                        .license(new License()
                                .name("MIT License")
                                .url("https://opensource.org/licenses/MIT")))
                .servers(List.of(
                        new Server()
                                .url("http://localhost:" + serverPort + contextPath)
                                .description("Servidor de Desenvolvimento"),
                        new Server()
                                .url("https://api.catequese.pt" + contextPath)
                                .description("Servidor de Produção")
                ));
    }
}