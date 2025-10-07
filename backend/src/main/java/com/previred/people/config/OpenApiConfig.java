package com.previred.people.config;

import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@Configuration
@OpenAPIDefinition(info = @Info(title = "People API", version = "v1", description = "CRUD de Personas"))
public class OpenApiConfig {
}
