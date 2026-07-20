package com.minimarket.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuracion central de OpenAPI Specification (OAS) para MiniMarket Plus.
 * Define la metadata general de la API (titulo, version, contacto) y el
 * esquema de seguridad basico usado para proteger los recursos, de manera
 * que Swagger UI permita autenticarse antes de probar los endpoints.
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI minimarketOpenAPI() {
        final String securitySchemeName = "basicAuth";

        return new OpenAPI()
                .info(new Info()
                        .title("MiniMarket Plus API")
                        .description("Documentacion de los microservicios de MiniMarket Plus: "
                                + "gestion de productos, categorias, carrito de compras, inventario, "
                                + "ventas y usuarios con roles. Incluye enlaces HATEOAS para facilitar "
                                + "la navegacion entre recursos relacionados.")
                        .version("v8.0")
                        .contact(new Contact()
                                .name("Sergio Mascareño")
                                .url("https://github.com/Zersource")))
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(new Components()
                        .addSecuritySchemes(securitySchemeName,
                                new SecurityScheme()
                                        .name(securitySchemeName)
                                        .type(SecurityScheme.Type.HTTP)
                                        .scheme("basic")));
    }
}
