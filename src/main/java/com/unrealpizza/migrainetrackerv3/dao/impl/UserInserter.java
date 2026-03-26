package com.unrealpizza.migrainetrackerv3.dao.impl;

import org.mariadb.jdbc.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserInserter {
    private static final Logger LOGGER = Logger.getLogger(UserInserter.class.getName());

    private final JdbcTemplate jdbcTemplate;

    public UserInserter(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer upsertUser(Integer userId, String googleUserId, String email, String lastName, String firstName) {
        if (userExists(userId)) {
            updateUserLastLoginDate(userId);
            return userId;
        } else {
            return insertNewUser(googleUserId, email, lastName, firstName);
        }
    }

    private boolean userExists(Integer userId) {
        String sql = "SELECT COUNT(*) FROM users WHERE user_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, userId);
        boolean exists = count > 0;
        LOGGER.log(Level.INFO, "User exists check for {0}: {1}", new Object[]{userId, exists});
        return exists;
    }

    public void updateUserLastLoginDate(Integer userId) {
        String sql = "UPDATE users SET last_login_date = NOW() WHERE user_id = ?";
        jdbcTemplate.update(sql, userId);
        LOGGER.log(Level.INFO, "Updated last_login_date for user {0}", userId);
    }

    private Integer insertNewUser(String googleUserId, String email, String lastName, String firstName) {
        String sql = "INSERT INTO users (google_user_id, email, last_name, first_name, user_created_date, last_login_date) " +
                "VALUES (?, ?, ?, ?, NOW(), NOW())";

        KeyHolder keyHolder = new GeneratedKeyHolder();
        jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, googleUserId);
            ps.setString(2, email);
            ps.setString(3, lastName);
            ps.setString(4, firstName);
            return ps;
        }, keyHolder);

        Integer newUserId = keyHolder.getKey().intValue();
        LOGGER.log(Level.INFO, "Inserted new user {0} with ID {1}", new Object[]{googleUserId, newUserId});
        return newUserId;
    }
}
