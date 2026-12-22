package com.microservicio.bdo.controller;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

        @Bean
        public OpenAPI customOpenAPI() {
                return new OpenAPI()
                        .info(new Info()
                                .title("API de Gestión de Incidencias - BDO")
                                .version("1.0.0")
                                .description("Microservicio REST para crear, consultar y actualizar el estado de incidencias.")
                                .contact(new Contact().name("Oriol Borràs")));
        }
}
