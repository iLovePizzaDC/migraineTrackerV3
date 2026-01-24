package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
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

    public Optional<DbUserVo> getUser(String googleUserId) {
        String sql = "SELECT * FROM users WHERE google_user_id = ?";
        try {
            DbUserVo user = jdbcTemplate.queryForObject(sql, USER_ROW_MAPPER, googleUserId);
            return Optional.ofNullable(user);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user found for google_user_id: {0}", googleUserId);
            return Optional.empty();
        }
    }

    public Optional<Integer> getUserIdByGoogleUserId(String googleUserId) {
        String sql = "SELECT user_id FROM users WHERE google_user_id = ?";
        try {
            Integer userId = jdbcTemplate.queryForObject(sql, Integer.class, googleUserId);
            return Optional.ofNullable(userId);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user ID found for google_user_id: {0}", googleUserId);
            return Optional.empty();
        }
    }

    public boolean getPremiumStatus(String googleUserId) {
        String sql = "SELECT is_premium_active FROM users WHERE google_user_id = ?";
        try {
            Boolean isPremium = jdbcTemplate.queryForObject(sql, Boolean.class, googleUserId);
            return Boolean.TRUE.equals(isPremium);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No premium status found for google_user_id: {0}", googleUserId);
            return false;
        }
    }
}
