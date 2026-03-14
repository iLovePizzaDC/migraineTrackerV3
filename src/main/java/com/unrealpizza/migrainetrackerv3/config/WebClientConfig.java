package com.unrealpizza.migrainetrackerv3.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.reactive.function.client.WebClient;

@Configuration
public class WebClientConfig {

    @Bean
    public WebClient webClient(
            @Value("${google.calendar.base-url}") String baseUrl
    ) {
        return WebClient.builder()
                .baseUrl(baseUrl)
                .codecs(cfg ->
                        cfg.defaultCodecs().maxInMemorySize(5 * 1024 * 1024))
                .build();
    }
}
