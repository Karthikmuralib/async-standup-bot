package com.standupsync.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        SecurityScheme securityScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("JWT token for API authentication");

        SecurityRequirement securityRequirement = new SecurityRequirement()
                .addList("Bearer JWT");

        return new OpenAPI()
                .info(new Info()
                        .title("StandupSync API")
                        .version("1.0.0")
                        .description("Async Standup Bot REST API for team communication")
                        .contact(new Contact()
                                .name("StandupSync Team")))
                .addSecurityItem(securityRequirement)
                .components(new Components()
                        .addSecuritySchemes("Bearer JWT", securityScheme));
    }
}
