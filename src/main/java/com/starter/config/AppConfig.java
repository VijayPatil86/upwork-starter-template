package com.starter.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;

@Configuration
public class AppConfig {

    /** Inject the clock instead of calling Instant.now(), so time-dependent code is easy to test. */
    @Bean
    public Clock clock() {
        return Clock.systemUTC();
    }

    @Bean
    public OpenAPI apiInfo() {
        return new OpenAPI().info(new Info()
                .title("Starter Service API")
                .version("v1")
                .description("Example CRUD API for orders. Use it as the pattern for new entities."));
    }
}
