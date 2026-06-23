package com.unrealpizza.migrainetrackerv3.model.capi;

public interface GoogleToken {
    Integer getUserId();

    void setUserId(Integer userId);

    String getAccessToken();

    void setAccessToken(String accessToken);

    String getRefreshToken();

    void setRefreshToken(String refreshToken);

    long getExpiresAt();

    void setExpiresAt(long expiresAt);

    boolean isExpired();
}
