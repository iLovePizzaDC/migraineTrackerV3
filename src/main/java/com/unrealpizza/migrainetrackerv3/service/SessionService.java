package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.SessionRepository;
import org.springframework.stereotype.Service;

@Service
public class SessionService {

    private final SessionRepository sessionRepository;

    public SessionService(SessionRepository sessionRepository) {
        this.sessionRepository = sessionRepository;
    }

    public void store(String sessionId, Integer userId) {
        long expiresAt = System.currentTimeMillis() + AuthCookieService.SESSION_MAX_AGE_SECONDS * 1000L;
        sessionRepository.save(sessionId, userId, expiresAt);
    }

    public Integer getUserId(String sessionId) {
        return sessionRepository.getUserId(sessionId);
    }

    public void remove(String sessionId) {
        sessionRepository.delete(sessionId);
    }
}
