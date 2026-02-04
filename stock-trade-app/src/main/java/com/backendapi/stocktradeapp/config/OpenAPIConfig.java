package com.backendapi.stocktradeapp.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityScheme;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI/Swagger configuration for API documentation
 * Configured with JWT Bearer token authentication
 */
@Configuration
public class OpenAPIConfig {

    /**
     * Configure OpenAPI documentation with JWT security scheme
     * Enables JWT Bearer token input in Swagger UI for testing endpoints
     */
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Stock Trade API")
                        .version("1.0.0")
                        .description("REST API for managing stock trades with CRUD operations, filtering, and aggregation. " +
                                "Uses JWT Bearer token authentication. " +
                                "To get a token, call POST /api/v1/auth/login with your credentials.")
                        .contact(new Contact()
                                .name("Stock Trade API Team")
                                .email("api@stocktrade.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0.html")))
                // Add JWT security requirement to all endpoints
                .addSecurityItem(new SecurityRequirement().addList("bearer-jwt"))
                .components(new io.swagger.v3.oas.models.Components()
                        // Define JWT security scheme
                        .addSecuritySchemes("bearer-jwt",
                                new SecurityScheme()
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("bearer")
                                        .bearerFormat("JWT")
                                        .description("Enter JWT token without 'Bearer' prefix")));
    }
}
