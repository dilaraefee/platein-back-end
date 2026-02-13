package com.example.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class CorsConfig {

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/api/**")  // Tüm /api/ ile başlayan endpointler için geçerli
                        .allowedOrigins("http://localhost:3000", "http://127.0.0.1:8000") // React frontend'in adresi
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // İzin verilen HTTP metodları
                        .allowCredentials(true) // Cookie ve Header'ları göndermeye izin ver
                        .allowedHeaders("*"); // Tüm header'lara izin ver
            }
        };
    }
}

