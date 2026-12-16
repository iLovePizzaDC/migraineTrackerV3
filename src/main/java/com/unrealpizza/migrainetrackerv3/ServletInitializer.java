package com.unrealpizza.migrainetrackerv3;

import org.jspecify.annotations.NullMarked;
import org.springframework.boot.builder.SpringApplicationBuilder;
import org.springframework.boot.web.servlet.support.SpringBootServletInitializer;

/** Discovered by Tomcat as a WebApplicationInitializer; not referenced from application code. */
@SuppressWarnings("unused")
@NullMarked
public class ServletInitializer extends SpringBootServletInitializer {

    @Override
    protected SpringApplicationBuilder configure(SpringApplicationBuilder application) {
        return application.sources(MigraineTrackerV3Application.class);
    }
}
