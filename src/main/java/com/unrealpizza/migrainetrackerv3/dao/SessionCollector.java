package com.unrealpizza.migrainetrackerv3.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class SessionCollector {

    private static final Logger LOGGER = Logger.getLogger(SessionCollector.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public SessionCollector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(String sessionId, Integer userId, long expiresAt) {
        jdbcTemplate.update("""
                    INSERT INTO sessions (session_id, user_id, expires_at)
                    VALUES (?, ?, ?)
                    ON DUPLICATE KEY UPDATE
                        user_id = VALUES(user_id),
                        expires_at = VALUES(expires_at)
                """, sessionId, userId, expiresAt);

        LOGGER.log(Level.INFO, "Upserted session for user {0}", userId);
    }

    public Integer getUserId(String sessionId) {

        return jdbcTemplate.query("""
                    SELECT user_id FROM sessions WHERE session_id = ? AND expires_at > ?
                """, rs -> {

            if (!rs.next()) return null;

            int foundUserId = rs.getInt("user_id");

            if (foundUserId == 0) {
                LOGGER.log(Level.INFO, "No user found for sessionId {0}", sessionId);
            } else {
                LOGGER.log(
                        Level.INFO, "User (ID: {0}) found for sessionId {1}",
                        new Object[]{foundUserId, sessionId}
                );
            }

            return foundUserId;
        }, sessionId, System.currentTimeMillis());
    }

    public void delete(String sessionId) {
        jdbcTemplate.update("DELETE FROM sessions WHERE session_id = ?", sessionId);

        LOGGER.log(Level.INFO, "Successfully deleted session (ID: {0}) from sessions table", sessionId);
    }
}
