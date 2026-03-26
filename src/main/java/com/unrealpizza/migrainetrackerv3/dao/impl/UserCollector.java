package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserCollector {
    private static final Logger LOGGER = Logger.getLogger(UserCollector.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public UserCollector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    private static final RowMapper<DbUserVo> USER_ROW_MAPPER = (rs, rowNum) ->
        new DbUserVo(
            rs.getInt("user_id"),
            rs.getString("google_user_id"),
            rs.getString("email"),
            rs.getString("last_name"),
            rs.getString("first_name"),
            rs.getDate("user_created_date"),
            rs.getDate("last_login_date")
        );

    public Optional<DbUserVo> getUser(Integer userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";
        try {
            DbUserVo user = jdbcTemplate.queryForObject(sql, USER_ROW_MAPPER, userId);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user found for user_id: {0}", userId);
            return Optional.empty();
        }
    }

    public Optional<Integer> getUserIdByGoogleUserId(String googleUserId) {
        String sql = "SELECT user_id FROM users WHERE google_user_id = ?";
        try {
            Integer userId = jdbcTemplate.queryForObject(sql, Integer.class, googleUserId);
            return Optional.of(userId);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user ID found for google_user_id: {0}", googleUserId);
            return Optional.empty();
        }
    }

    public Optional<String> getGoogleUserIdByUserId(Integer userId) {
        String sql = "SELECT user_id FROM users WHERE user_id = ?";
        try {
            String googleUserId = jdbcTemplate.queryForObject(sql, String.class, userId);
            return Optional.of(googleUserId);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user ID found for google_user_id: {0}", userId);
            return Optional.empty();
        }
    }

    public boolean getPremiumStatus(Integer userId) {
        String sql = "SELECT is_premium_active FROM users WHERE user_id = ?";
        try {
            return Boolean.TRUE.equals(jdbcTemplate.queryForObject(sql, Boolean.class, userId));
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No premium status found for user_id: {0}", userId);
            return false;
        }
    }
}
