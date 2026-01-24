package com.unrealpizza.migrainetrackerv3.service.impl;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
    public record GoogleTokens(String accessToken, String refreshToken) {}

    private final Map<String, GoogleTokens> storage = new ConcurrentHashMap<>();

    public void store(String sessionId, String accessToken, String refreshToken) {
        storage.put(sessionId, new GoogleTokens(accessToken, refreshToken));
    }

    public GoogleTokens get(String sessionId) {
        return storage.get(sessionId);
    }

    public void remove(String sessionId) {
        storage.remove(sessionId);
    }
}
