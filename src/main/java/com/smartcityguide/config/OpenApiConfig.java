package com.smartcityguide.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI smartCityGuideOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("SmartCity Guide REST API")
                        .description("REST API Documentation for SmartCity Guide - Advanced Java Full-Stack Project")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("SmartCity Development Team")
                                .email("support@smartcityguide.com"))
                        .license(new License().name("Apache 2.0")));
    }
}
