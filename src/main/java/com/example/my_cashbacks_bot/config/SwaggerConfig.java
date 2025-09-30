package com.example.my_cashbacks_bot.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.Contact;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {
    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Cashback Bot API")
                        .version("1.0")
                        .description("REST API для управления картами и кэшбэками")
                        .contact(new Contact()
                                .name("Support")
                                .email("support@cashbackbot.com")));
    }
}
