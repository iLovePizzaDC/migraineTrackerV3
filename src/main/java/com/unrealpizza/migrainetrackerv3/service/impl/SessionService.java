package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.SessionCollector;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    private final SessionCollector sessionCollector;

    public SessionService(SessionCollector sessionCollector) {
        this.sessionCollector = sessionCollector;
    }

    public void store(String sessionId, Integer userId) {
        long expiresAt = System.currentTimeMillis() + (1000L * 60 * 60 * 24 * 30);
        sessionCollector.save(sessionId, userId, expiresAt);
    }

    public Integer getUserId(String sessionId) {
        return sessionCollector.getUserId(sessionId);
    }

    public void remove(String sessionId) {
        sessionCollector.delete(sessionId);
    }
}
