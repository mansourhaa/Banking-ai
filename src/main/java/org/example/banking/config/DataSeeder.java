package org.example.banking.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class DataSeeder {

    @Bean
    public CommandLineRunner seedData() {
        return args -> {
            log.info("✅ DataSeeder disabled - using imported database!");
        };
    }
}