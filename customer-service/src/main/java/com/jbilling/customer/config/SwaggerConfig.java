package com.jbilling.customer.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    
    @Bean
    public OpenAPI customerServiceAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Customer Service API")
                        .description("jBilling Customer Management Microservice")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("jBilling Team")
                                .email("support@jbilling.com")));
    }
}
