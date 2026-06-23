package com.unrealpizza.migrainetrackerv3.model.impl;


import com.unrealpizza.migrainetrackerv3.model.capi.GoogleTokenResponse;

import java.util.Map;

public class GoogleTokenResponseVo implements GoogleTokenResponse {
    private final String accessToken;
    private final String refreshToken;
    private final long expiresIn;

    private GoogleTokenResponseVo(String accessToken, String refreshToken, long expiresIn) {
        this.accessToken = accessToken;
        this.refreshToken = refreshToken;
        this.expiresIn = expiresIn;
    }

    public static GoogleTokenResponse fromMap(Map<String, Object> body) {
        String accessToken = (String) body.get("access_token");
        String refreshToken = (String) body.get("refresh_token");
        long expiresIn = ((Number) body.getOrDefault("expires_in", 3600)).longValue();
        return new GoogleTokenResponseVo(accessToken, refreshToken, expiresIn);
    }

    @Override
    public String getAccessToken() {
        return accessToken;
    }

    @Override
    public String getRefreshToken() {
        return refreshToken;
    }

    @Override
    public boolean hasRefreshToken() {
        return refreshToken != null && !refreshToken.isBlank();
    }

    @Override
    public long getExpiresIn() {
        return expiresIn;
    }
}
