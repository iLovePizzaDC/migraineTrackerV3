package com.unrealpizza.migrainetrackerv3.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserInserter {
    private static final Logger LOGGER = Logger.getLogger(UserInserter.class.getName());

    private final JdbcTemplate jdbcTemplate;

    public UserInserter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void upsertUser(Integer userId, String googleUserId, String email, String lastName, String firstName) {
        if (userExists(userId)) {
            updateUserLastLoginDate(userId);
        } else {
            insertNewUser(googleUserId, email, lastName, firstName);
        }
    }

    private boolean userExists(Integer userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        boolean exists = count > 0;
        LOGGER.log(Level.INFO, "User exists check for {0}: {1}", new Object[]{userId, exists});
        return exists;
    }

    private void updateUserLastLoginDate(Integer userId) {
        String sql = "UPDATE users SET last_login_date = NOW() WHERE user_id = ?";
        jdbcTemplate.update(sql, userId);
        LOGGER.log(Level.INFO, "Updated last_login_date for user {0}", userId);
    }

    private void insertNewUser(String googleUserId, String email, String lastName, String firstName) {
        String sql = "INSERT INTO users (google_user_id, email, last_name, first_name, user_created_date, last_login_date) " +
                "VALUES (?, ?, ?, ?, NOW(), NOW())";
        jdbcTemplate.update(sql, googleUserId, email, lastName, firstName);
        LOGGER.log(Level.INFO, "Inserted new user {0}", googleUserId);
    }

    public void updatePremiumStatus(Integer userId, boolean oldStatus) {
        String sql = "UPDATE users SET is_premium_active = ? WHERE user_id = ?";
        jdbcTemplate.update(sql, !oldStatus, userId);
        LOGGER.log(Level.INFO, "Updated premium status for user {0} to {1}", new Object[]{userId, !oldStatus});
    }
}
