package com.grupo5.cronoclase.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    private static final String SECURITY_SCHEME_NAME = "bearerAuth";

    @Bean
    public OpenAPI cronoclaseOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("CronoClase API - Grupo 5")
                        .description(
                            "API REST para la gestión de cursos, evaluaciones, entregas y estudiantes. " +
                            "Incluye autenticación JWT. Primero haz login en /api/auth/login, " +
                            "luego usa el token en el botón 'Authorize' con formato: Bearer <token>"
                        )
                        .version("2.0.0")
                        .contact(new Contact()
                                .name("Grupo 5")
                                .email("grupo5@cronoclase.com"))
                        .license(new License()
                                .name("MIT License")))
                // Esquema de seguridad JWT Bearer
                .addSecurityItem(new SecurityRequirement().addList(SECURITY_SCHEME_NAME))
                .components(new Components()
                        .addSecuritySchemes(SECURITY_SCHEME_NAME,
                                new SecurityScheme()
                                        .name(SECURITY_SCHEME_NAME)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")));
    }
}
