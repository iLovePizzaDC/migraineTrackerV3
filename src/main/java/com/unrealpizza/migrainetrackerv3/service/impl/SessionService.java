package com.unrealpizza.migrainetrackerv3.service.impl;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class SessionService {
    public record SessionData(
            Integer userId
    ) {}

    private final Map<String, SessionData> storage = new ConcurrentHashMap<>();

    public void store(String sessionId, Integer userId) {

        storage.put(sessionId, new SessionData(userId));
    }

    public SessionData get(String sessionId) {
        return storage.get(sessionId);
    }

    public void remove(String sessionId) {
        storage.remove(sessionId);
    }
}
