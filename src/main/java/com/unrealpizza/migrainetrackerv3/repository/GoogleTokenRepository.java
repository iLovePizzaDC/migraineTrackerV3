package com.unrealpizza.migrainetrackerv3.repository;

import com.unrealpizza.migrainetrackerv3.dto.GoogleTokenDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class GoogleTokenRepository {

    private static final Logger LOGGER = Logger.getLogger(GoogleTokenRepository.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public GoogleTokenRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void save(GoogleTokenDto token) {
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

        LOGGER.log(Level.INFO, "Upserted google_token for user {0}", token.getUserId());
    }

    public GoogleTokenDto get(Integer userId) {

        return jdbcTemplate.query("""
                        SELECT * FROM google_tokens WHERE user_id = ?
                        """, rs -> {
                    if (!rs.next()) return null;

                    GoogleTokenDto token = new GoogleTokenDto();
                    token.setAccessToken(rs.getString("access_token"));
                    token.setExpiresAt(rs.getLong("expires_at"));

                    token.setRefreshToken(rs.getString("refresh_token"));
                    token.setUserId(userId);

                    return token;
                },
                userId);
    }
}
