package com.hcl.day31;

import io.swagger.v3.oas.models.*;
import io.swagger.v3.oas.models.info.*;
import org.springframework.context.annotation.*;

@Configuration
public class OpenApiConfig {
    @Bean
    OpenAPI catalog() {
        return new OpenAPI().info(new Info()
                .title("HCL Day 31 \u2013 Books Management API").version("1.0.0")
                .description("RESTful Books API documentation using OpenAPI 3.0")
                .contact(new Contact().name("HCL Training Project")));
    }
}
