package com.unrealpizza.migrainetrackerv3.repository;

import com.unrealpizza.migrainetrackerv3.dto.DbUserDto;
import org.mariadb.jdbc.Statement;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.util.Objects;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserRepository {

    private static final Logger LOGGER = Logger.getLogger(UserRepository.class.getName());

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

    public UserRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Optional<DbUserDto> getUser(Integer userId) {
        String sql = "SELECT * FROM users WHERE user_id = ?";

        try {
            DbUserDto user = jdbcTemplate.queryForObject(sql, USER_ROW_MAPPER, userId);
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
            return Optional.ofNullable(userId);
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "No user ID found for google_user_id: {0}", googleUserId);
            return Optional.empty();
        }
    }

    public Integer insertNewUser(String googleUserId, String email, String lastName, String firstName) {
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

        Integer newUserId = Objects.requireNonNull(keyHolder.getKey()).intValue();
        LOGGER.log(Level.INFO, "Inserted new user (ID: {0}) with google_user_id {1}", new Object[]{newUserId, googleUserId});
        return newUserId;
    }

    public void updateUserLastLoginDate(Integer userId) {
        jdbcTemplate.update("UPDATE users SET last_login_date = NOW() WHERE user_id = ?", userId);
        LOGGER.log(Level.INFO, "Updated last_login_date for user {0}", userId);
    }
}
