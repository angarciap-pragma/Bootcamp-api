package com.onclass.bootcamp.infrastructure.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

// Declara metadatos OpenAPI del microservicio.
@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Bootcamp API",
                version = "1.0.0",
                description = "Reactive microservice for bootcamp registration",
                contact = @Contact(name = "On-Class")
        )
)
public class OpenApiConfig {
}

