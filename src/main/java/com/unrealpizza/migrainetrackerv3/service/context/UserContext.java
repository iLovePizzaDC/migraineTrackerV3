package com.unrealpizza.migrainetrackerv3.service.context;

public record UserContext(
        Integer userId,
        String accessToken
) {}
