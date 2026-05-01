package com.fluxbarbearia.api.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Flux Barbearia API")
                        .version("1.0")
                        .description("Sistema de agendamento online para barbearias com sistema de fidelidade.")
                        .contact(new Contact()
                                .name("Suporte Flux")
                                .email("contato@fluxbarbearia.com")));
    }
}