package com.retailops.retail_order_service.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.servers.Server;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI retailOrderServiceOpenAPI() {

        return new OpenAPI()
                .info(new Info()
                        .title("Retail Order Service API")
                        .description("""
                    REST APIs for managing retail customers,
                    orders, order items and order lifecycle.
                    Built using Spring Boot, WebFlux,
                    R2DBC and PostgreSQL.
                    """)
                        .version("1.0.0"))
                .servers(List.of(
                        new Server()
                                .url("/")
                                .description("Current server")
                ));
    }
}