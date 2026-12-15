package com.unrealpizza.migrainetrackerv3.service;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Service;

@Service
public class AuthCookieService {

    public static final String SESSION_COOKIE = "MT_session";
    public static final String REFRESH_COOKIE = "refreshToken";
    public static final long SESSION_MAX_AGE_SECONDS = 60L * 60L * 24L * 30L;
    public static final long REFRESH_MAX_AGE_SECONDS = 60L * 60L * 24L * 365L;

    public static String read(HttpServletRequest request, String name) {
        Cookie[] cookies = request.getCookies();
        if (cookies == null) {
            return null;
        }

        for (Cookie cookie : cookies) {
            if (name.equals(cookie.getName())) {
                return cookie.getValue();
            }
        }

        return null;
    }

    public void writeSessionCookie(HttpServletResponse response, String sessionId) {
        write(response, buildSessionCookie(sessionId));
    }

    public void writeRefreshTokenCookie(HttpServletResponse response, String refreshToken) {
        write(response, buildRefreshTokenCookie(refreshToken));
    }

    public void writeExpiredCookies(HttpServletResponse response) {
        expiredCookieHeaders().getOrEmpty(HttpHeaders.SET_COOKIE)
                .forEach(value -> response.addHeader(HttpHeaders.SET_COOKIE, value));
    }

    public HttpHeaders expiredCookieHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.SET_COOKIE, expired(SESSION_COOKIE).toString());
        headers.add(HttpHeaders.SET_COOKIE, expired(REFRESH_COOKIE).toString());
        return headers;
    }

    private ResponseCookie buildSessionCookie(String sessionId) {
        return baseCookie(SESSION_COOKIE, sessionId)
                .maxAge(SESSION_MAX_AGE_SECONDS)
                .build();
    }

    private ResponseCookie buildRefreshTokenCookie(String refreshToken) {
        return baseCookie(REFRESH_COOKIE, refreshToken)
                .maxAge(REFRESH_MAX_AGE_SECONDS)
                .build();
    }

    private ResponseCookie expired(String name) {
        return baseCookie(name, "")
                .maxAge(0)
                .build();
    }

    private void write(HttpServletResponse response, ResponseCookie cookie) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie.toString());
    }

    private ResponseCookie.ResponseCookieBuilder baseCookie(String name, String value) {
        return ResponseCookie.from(name, value)
                .httpOnly(true)
                .secure(true)
                .sameSite("Lax")
                .path("/");
    }
}
