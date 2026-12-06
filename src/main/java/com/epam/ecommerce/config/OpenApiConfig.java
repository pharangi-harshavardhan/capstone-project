package com.epam.ecommerce.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(info = @Info(
        title = "JPA E-Commerce API",
        version = "1.0.0",
        description = "Spring Boot REST API backed by Spring Data JPA, Hibernate, Flyway & PostgreSQL."
))
public class OpenApiConfig {
}
