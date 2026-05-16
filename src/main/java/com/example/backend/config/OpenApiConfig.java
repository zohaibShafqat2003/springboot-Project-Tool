// src/main/java/com/example/backend/config/OpenApiConfig.java
package com.example.backend.config;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.OpenAPI;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI projectManagementApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("AI-Project Management API")
                        .description("CRUD operations for Projects, Tasks, Budgets")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Your Name or Team")
                                .email("you@example.com")
                        )
                );
    }
}
