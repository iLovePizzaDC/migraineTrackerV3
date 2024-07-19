package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserCollector {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/MigraineTracker";
    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "alHi5921niBe";

    private static final Logger LOGGER = Logger.getLogger(UserCollector.class.getName());

    public DbUserVo getUser(String googleUserId) {

        String sql = "SELECT * FROM users WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, googleUserId);
            LOGGER.log(Level.INFO, "Executing query to fetch user with google_user_id: {0}", googleUserId);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    LOGGER.log(Level.INFO, "User {0} found", googleUserId);

                    return new DbUserVo(
                            resultSet.getInt("user_id"),
                            resultSet.getString("google_user_id"),
                            resultSet.getString("email"),
                            resultSet.getString("last_name"),
                            resultSet.getString("first_name"),
                            resultSet.getDate("user_created_date"),
                            resultSet.getDate("last_login_date")
                    );
                } else {

                    LOGGER.log(Level.WARNING, "User {0} not found", googleUserId);
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error fetching user data for google_user_id: " + googleUserId, e);

            throw new RuntimeException("Error fetching user data", e);
        }

        return null;
    }

    public Integer getUserIdByGoogleUserId(String googleUserId) {

        String sql = "SELECT user_id FROM users WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, googleUserId);
            LOGGER.log(Level.INFO, "Executing query to fetch user_id with google_user_id: {0}", googleUserId);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("user_id");
                    LOGGER.log(Level.INFO, "User ID {0} found for google_user_id: {1}", new Object[]{userId, googleUserId});

                    return userId;
                } else {

                    LOGGER.log(Level.WARNING, "User ID not found for google_user_id: {0}", googleUserId);
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error fetching user ID for google_user_id: " + googleUserId, e);

            throw new RuntimeException("Error fetching user ID", e);
        }

        return null;
    }
}