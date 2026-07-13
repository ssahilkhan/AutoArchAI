package com.autoarchai.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("AutoArchAI API")
                        .description("Intelligent Software Architecture Recommendation System using Hybrid AI and Rule-Based Reasoning. Includes Requirement Intelligence Module (RIM) for deterministic requirement extraction and classification, Hybrid Requirement Reasoning Engine (HRRE) for AI-powered requirement analysis, and Enterprise Software Architecture Decision Engine (ESADE) for converting requirements into engineering decisions.")
                        .version("10.10.0")
                        .contact(new Contact()
                                .name("AutoArchAI Team")
                                .email("team@autoarchai.com"))
                        .license(new License()
                                .name("Apache 2.0")
                                .url("https://www.apache.org/licenses/LICENSE-2.0")));
    }

}
