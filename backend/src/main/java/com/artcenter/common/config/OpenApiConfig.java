package com.artcenter.common.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * OpenAPI / Swagger UI metadata configuration (ART-119).
 */
@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI artCenterOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("ArtCenter Core API")
                        .version("0.1.0")
                        .description("Modular monolithic REST API for the ArtCenter platform."));
    }
}
