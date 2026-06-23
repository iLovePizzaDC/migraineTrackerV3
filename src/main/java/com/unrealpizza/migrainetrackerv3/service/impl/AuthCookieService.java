package com.unrealpizza.migrainetrackerv3.service.impl;

import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class AuthCookieService {

    private static final long SESSION_MAX_AGE_SECONDS = 60L * 60L * 24L * 30L;
    private static final long REFRESH_MAX_AGE_SECONDS = 60L * 60L * 24L * 365L;

    public ResponseCookie buildSessionCookie(String sessionId) {
        return baseCookie("MT_session", sessionId)
                .maxAge(SESSION_MAX_AGE_SECONDS)
                .build();
    }

    public ResponseCookie buildRefreshTokenCookie(String refreshToken) {
        return baseCookie("refreshToken", refreshToken)
                .maxAge(REFRESH_MAX_AGE_SECONDS)
                .build();
    }

    public ResponseCookie buildExpiredSessionCookie() {
        return baseCookie("MT_session", "")
                .maxAge(0)
                .build();
    }

    public ResponseCookie buildExpiredRefreshTokenCookie() {
        return baseCookie("refreshToken", "")
                .maxAge(0)
                .build();
    }

    private ResponseCookie.ResponseCookieBuilder baseCookie(String name, String value) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/");
    }
}