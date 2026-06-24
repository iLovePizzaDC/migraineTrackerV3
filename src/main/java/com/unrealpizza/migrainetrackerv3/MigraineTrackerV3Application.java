package com.unrealpizza.migrainetrackerv3;

import org.jspecify.annotations.NonNull;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

@SpringBootApplication
public class MigraineTrackerV3Application {

    public static void main(String[] args) {
        SpringApplication.run(MigraineTrackerV3Application.class, args);
    }

    @Bean
    public WebMvcConfigurer webMvcConfigurer() {

        return new WebMvcConfigurer() {

            @Override
            public void addResourceHandlers(@NonNull ResourceHandlerRegistry registry) {
                registry.addResourceHandler("/**")
                        .addResourceLocations("classpath:/static/")
                        .resourceChain(true)
                        .addResolver(new ReactPathResourceResolver());
            }

            @Override
            public void addCorsMappings(@NonNull CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOrigins("http://localhost:8080", "http://localhost:3000", "http://localhost:5173", "https://migrainetracker.de")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "HEAD", "OPTIONS")
                        .allowCredentials(true)
                        .maxAge(3600);
            }
        };
    }

    private static class ReactPathResourceResolver extends PathResourceResolver {

        @Override
        protected org.springframework.core.io.Resource getResource(@NonNull String resourcePath,
                                                                   @NonNull Resource location) {
            try {
                org.springframework.core.io.Resource resource = location.createRelative(resourcePath);
                if (resource.exists() && resource.isReadable()) {

                    return resource;
                } else {

                    return location.createRelative("index.html");
                }
            } catch (Exception e) {

                return null;
            }
        }
    }
}