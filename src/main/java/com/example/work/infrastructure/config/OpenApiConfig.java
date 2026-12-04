package com.example.work.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI workOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Work API")
                        .description("API REST para la gestión de productos y sus imágenes")
                        .version("v1"));
    }
}
