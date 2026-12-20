package com.matrenteria.syllabusplanner.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI configuracionOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Syllabus Planner API")
                        .version("1.0.0")
                        .description("API REST para gestionar sílabos, evaluaciones, notas y horarios universitarios"));
    }
}