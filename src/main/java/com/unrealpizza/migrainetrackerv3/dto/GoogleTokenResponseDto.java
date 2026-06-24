package com.unrealpizza.migrainetrackerv3.dto;

import java.util.Map;

public class GoogleTokenResponseDto {

    private final String accessToken;
    private final String refreshToken;
    private final long expiresIn;

    private GoogleTokenResponseDto(String accessToken, String refreshToken, long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }

    public static GoogleTokenResponseDto fromMap(Map<String, Object> body) {
        String accessToken = (String) body.get("access_token");
        String refreshToken = (String) body.get("refresh_token");
        long expiresIn = ((Number) body.getOrDefault("expires_in", 3600)).longValue();

        return new GoogleTokenResponseDto(accessToken, refreshToken, expiresIn);
    }

    public String getAccessToken() {
        return accessToken;
    }

    public String getRefreshToken() {
        return refreshToken;
    }

    public boolean hasRefreshToken() {
        return refreshToken != null && !refreshToken.isBlank();
    }

    public long getExpiresIn() {
        return expiresIn;
    }
}
