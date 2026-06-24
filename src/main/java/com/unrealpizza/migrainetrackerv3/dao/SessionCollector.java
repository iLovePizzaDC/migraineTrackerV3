package com.unrealpizza.migrainetrackerv3.dao;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class SessionCollector {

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
    }

    public Integer getUserId(String sessionId) {

        return jdbcTemplate.query("""
                    SELECT user_id FROM sessions WHERE session_id = ? AND expires_at > ?
                """, rs -> {

            if (!rs.next()) return null;

            return rs.getInt("user_id");
        }, sessionId, System.currentTimeMillis());
    }

    public void delete(String sessionId) {
        jdbcTemplate.update("DELETE FROM sessions WHERE session_id = ?", sessionId);
    }
}
