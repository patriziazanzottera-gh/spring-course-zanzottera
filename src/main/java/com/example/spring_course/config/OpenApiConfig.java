package com.example.spring_course.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
    info = @Info(
        title = "API Gestione Ordini",
        version = "1.0",
        description = "API per la gestione degli ordini e dello storico documentale"
    )
)
public class OpenApiConfig {
}