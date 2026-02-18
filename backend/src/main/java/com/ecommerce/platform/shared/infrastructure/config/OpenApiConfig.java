package com.ecommerce.platform.shared.infrastructure.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(buildApiInfo())
                .components(buildSecurityComponents());
    }

    private Info buildApiInfo() {
        return new Info()
                .title("E-Commerce Platform API")
                .version("1.0")
                .description("REST API for the E-Commerce Platform supporting product catalog, "
                        + "shopping cart, orders, and user management.")
                .contact(new Contact()
                        .name("E-Commerce Team")
                        .email("support@ecommerce-platform.com"));
    }

    private Components buildSecurityComponents() {
        SecurityScheme bearerScheme = new SecurityScheme()
                .type(SecurityScheme.Type.HTTP)
                .scheme("bearer")
                .bearerFormat("JWT")
                .description("Enter your JWT token");

        return new Components()
                .addSecuritySchemes("bearerAuth", bearerScheme);
    }
}
