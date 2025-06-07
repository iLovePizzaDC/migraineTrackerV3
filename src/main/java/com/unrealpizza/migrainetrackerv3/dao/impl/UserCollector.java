package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.DbUserVo;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserCollector {

    private static final String DB_URL = "jdbc:mariadb://localhost:3306/MigraineTracker";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "alHi5921niBe";
    private final String GOOGLE_USER_ID;
    private static final Logger LOGGER = Logger.getLogger(UserCollector.class.getName());

    public UserCollector(String googleUserId) {

        this.GOOGLE_USER_ID = googleUserId;
    }

    public DbUserVo getUser() {

        String sql = "SELECT * FROM users WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, GOOGLE_USER_ID);

            LOGGER.log(Level.INFO, "Executing query to fetch user details for google_user_id: {0}", GOOGLE_USER_ID);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    LOGGER.log(Level.INFO, "User found for google_user_id: {0}", GOOGLE_USER_ID);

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

                    LOGGER.log(Level.WARNING, "No user found for google_user_id: {0}", GOOGLE_USER_ID);
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error occurred while fetching user details for google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error fetching user details", e);
        }

        return null;
    }

    public Integer getUserIdByGoogleUserId() {

        String sql = "SELECT user_id FROM users WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, GOOGLE_USER_ID);

            LOGGER.log(Level.INFO, "Executing query to fetch user_id for google_user_id: {0}", GOOGLE_USER_ID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    int userId = rs.getInt("user_id");

                    LOGGER.log(Level.INFO, "User ID {0} found for google_user_id: {1}", new Object[]{userId, GOOGLE_USER_ID});

                    return userId;
                } else {

                    LOGGER.log(Level.WARNING, "No user ID found for google_user_id: {0}", GOOGLE_USER_ID);
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error occurred while fetching user ID for google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error fetching user ID", e);
        }

        return null;
    }

    public boolean getPremiumStatus() {

        String sql = "SELECT is_premium_active FROM users WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setString(1, GOOGLE_USER_ID);

            LOGGER.log(Level.INFO, "Executing query to fetch premium status for google_user_id: {0}", GOOGLE_USER_ID);

            try (ResultSet rs = pstmt.executeQuery()) {

                if (rs.next()) {

                    boolean hasPremium = rs.getBoolean("is_premium_active");

                    LOGGER.log(Level.INFO, "Premium status for google_user_id: {0} is {1}", new Object[]{GOOGLE_USER_ID, hasPremium});

                    return hasPremium;
                } else {

                    LOGGER.log(Level.WARNING, "No premium status found for google_user_id: {0}", GOOGLE_USER_ID);
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error occurred while fetching premium status for google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error fetching premium status", e);
        }

        return false;
    }
}
