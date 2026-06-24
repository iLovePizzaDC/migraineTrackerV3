package com.unrealpizza.migrainetrackerv3.dto;

import java.util.Map;

// TODO convert to jackson dto?
public class GoogleTokenResponseDto {

    private final String access_token;
    private final String refresh_token;
    private final long expires_in;

    private GoogleTokenResponseDto(String access_token, String refresh_token, long expires_in) {
        this.access_token = access_token;
        this.refresh_token = refresh_token;
        this.expires_in = expires_in;
    }

    public static GoogleTokenResponseDto fromMap(Map<String, Object> body) {
        String accessToken = (String) body.get("access_token");
        String refreshToken = (String) body.get("refresh_token");
        long expiresIn = ((Number) body.getOrDefault("expires_in", 3600)).longValue();

        return new GoogleTokenResponseDto(accessToken, refreshToken, expiresIn);
    }

    public String getAccess_token() {
        return access_token;
    }

    public String getRefresh_token() {
        return refresh_token;
    }

    public boolean hasRefreshToken() {
        return refresh_token != null && !refresh_token.isBlank();
    }

    public long getExpires_in() {
        return expires_in;
    }
}
