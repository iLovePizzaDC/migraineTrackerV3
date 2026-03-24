package com.unrealpizza.migrainetrackerv3.service.impl;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
    public record SessionData(
            String accessToken,
            String refreshToken,
            String googleUserId,
            Integer userId,
            Map<String, Object> user
    ) {}

    private final Map<String, SessionData> storage = new ConcurrentHashMap<>();

    public void store(
            String sessionId,
            String accessToken,
            String refreshToken,
            String googleUserId,
            Integer userId,
            Map<String, Object> user) {

        storage.put(sessionId,
                new SessionData(accessToken, refreshToken, googleUserId, userId, user)
        );
    }

    public SessionData get(String sessionId) {
        return storage.get(sessionId);
    }

    public void remove(String sessionId) {
        storage.remove(sessionId);
    }
}
