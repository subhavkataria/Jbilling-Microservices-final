package com.jbilling.mediation.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI mediationServiceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Mediation Service API")
                        .description("jBilling CDR Processing and Mediation Microservice")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("jBilling Team")
                                .email("support@jbilling.com")));
    }
}
