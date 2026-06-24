package com.unrealpizza.migrainetrackerv3;

import org.jspecify.annotations.NonNull;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(@NonNull SpringApplicationBuilder application) {
        return application.sources(MigraineTrackerV3Application.class);
    }
}