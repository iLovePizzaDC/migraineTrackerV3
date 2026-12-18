package com.unrealpizza.migrainetrackerv3.config;

import org.jspecify.annotations.NonNull;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.Resource;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import org.springframework.web.servlet.resource.PathResourceResolver;

@Configuration
@Profile("prod")
public class ProdWebConfig implements WebMvcConfigurer {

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
                .allowedOrigins("https://migraine.nicobetz.de")
                .allowedMethods(
                        "GET",
                        "POST",
                        "PUT",
                        "PATCH",
                        "DELETE",
                        "HEAD",
                        "OPTIONS"
                )
                .allowCredentials(true)
                .maxAge(3600);
    }


    private static class ReactPathResourceResolver extends PathResourceResolver {

        @Override
        protected Resource getResource(
                @NonNull String resourcePath,
                @NonNull Resource location
        ) {
            try {
                Resource resource = location.createRelative(resourcePath);
                if (resource.exists() && resource.isReadable()) {

                    return resource;
                }

                Resource index = location.createRelative("index.html");
                if (index.exists() && index.isReadable()) {

                    return index;
                }

                return null;

            } catch (Exception e) {

                return null;
            }
        }
    }
}