package com.unrealpizza.migrainetrackerv3.dao;

import com.unrealpizza.migrainetrackerv3.dto.DbUserDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserCollector {

    private static final Logger LOGGER = Logger.getLogger(UserCollector.class.getName());

    private static final RowMapper<DbUserDto> USER_ROW_MAPPER = (rs, rowNum) ->
            new DbUserDto(
                    rs.getInt("user_id"),
                    rs.getString("google_user_id"),
                    rs.getString("email"),
                    rs.getString("last_name"),
                    rs.getString("first_name"),
                    rs.getDate("user_created_date"),
                    rs.getDate("last_login_date")
            );

    private final JdbcTemplate jdbcTemplate;

    public UserCollector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<DbUserDto> getUser(Integer userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try {
            DbUserDto user = jdbcTemplate.queryForObject(sql, USER_ROW_MAPPER, userId);
            Optional<DbUserDto> foundUser = Optional.ofNullable(user);

            LOGGER.log(Level.INFO, "User found for user_id: {0}", userId);

            return foundUser;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user found for user_id: {0}", userId);

            return Optional.empty();
        }
    }

    public Optional<Integer> getUserIdByGoogleUserId(String googleUserId) {
        String sql = "SELECT user_id FROM users WHERE google_user_id = ?";

        try {
            Integer userId = jdbcTemplate.queryForObject(sql, Integer.class, googleUserId);
            Optional<Integer> foundUser = Optional.ofNullable(userId);

            LOGGER.log(Level.INFO, "User ID found for google_user_id: {0}", googleUserId);

            return foundUser;
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user ID found for google_user_id: {0}", googleUserId);

            return Optional.empty();
        }
    }
}