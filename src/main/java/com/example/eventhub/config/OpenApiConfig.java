package com.example.eventhub.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI eventHubOpenAPI() {
        final String securitySchemeName = "bearerAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("EventHub API")
                        .description("""
                                API de gerenciamento de eventos, participantes e inscricoes.

                                Regras principais:
                                - Eventos sao fechados automaticamente ao atingir a lotacao.
                                - Cancelar uma inscricao libera a vaga e reabre eventos fechados por lotacao.
                                - Eventos fechados manualmente ou cancelados nao reabrem automaticamente.
                                """)
                        .version("1.0.0")
                        .contact(new Contact().name("EventHub"))
                )
                .components(new Components()
                        .addSecuritySchemes(
                                securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                        )
                )
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName));
    }
}
