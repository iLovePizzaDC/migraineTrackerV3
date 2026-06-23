package com.unrealpizza.migrainetrackerv3.model.capi;


public interface GoogleTokenResponse {

    String getAccessToken();

    String getRefreshToken();

    boolean hasRefreshToken();

    long getExpiresIn();
}
