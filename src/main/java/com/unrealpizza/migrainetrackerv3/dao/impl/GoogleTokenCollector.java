package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.GoogleToken;
import com.unrealpizza.migrainetrackerv3.model.impl.GoogleTokenVo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class GoogleTokenCollector {

    private final JdbcTemplate jdbcTemplate;

    public GoogleTokenCollector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(GoogleToken token) {
        jdbcTemplate.update("""
            INSERT INTO google_tokens (user_id, access_token, refresh_token, expires_at)
            VALUES (?, ?, ?, ?)
            ON DUPLICATE KEY UPDATE
                access_token = VALUES(access_token),
                refresh_token = COALESCE(VALUES(refresh_token), refresh_token),
                expires_at = VALUES(expires_at)
            """,
            token.getUserId(),
            token.getAccessToken(),
            token.getRefreshToken(),
            token.getExpiresAt()
        );
    }

    public GoogleToken get(Integer userId) {
        return jdbcTemplate.query("""
            SELECT * FROM google_tokens WHERE user_id = ?
            """, rs -> {
                if (!rs.next()) return null;

                GoogleToken token = new GoogleTokenVo();
                token.setAccessToken(rs.getString("access_token"));
                token.setExpiresAt(rs.getLong("expires_at"));

                token.setRefreshToken(rs.getString("refresh_token"));
                token.setUserId(userId);

                return token;
            },
        userId);
    }
}
