package com.unrealpizza.migrainetrackerv3.dao.impl;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserInserter {

    private static final String DB_URL = "jdbc:mariadb://localhost:3306/MigraineTracker";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "alHi5921niBe";
    private final String GOOGLE_USER_ID;
    private String email;
    private String lastName;
    private String firstName;

    private static final Logger LOGGER = Logger.getLogger(UserInserter.class.getName());

    public UserInserter(String googleUserId) {

        this.GOOGLE_USER_ID = googleUserId;
    }

    public UserInserter(String googleUserId, String email, String lastName, String firstName) {

        this.GOOGLE_USER_ID = googleUserId;
        this.email = email;
        this.lastName = lastName;
        this.firstName = firstName;
    }

    public void upsertUser() {

        try (Connection connection = getConnection()) {

            if (userExists(connection)) {
                updateUserLastLoginDate(connection);
            } else {
                insertNewUser(connection);
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error inserting or updating user with google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error inserting or updating user", e);
        }
    }

    public void updatePremiumStatus(boolean oldStatus) {

        String sql = "UPDATE users SET is_premium_active = ? WHERE google_user_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setBoolean(1, !oldStatus);
            statement.setString(2, GOOGLE_USER_ID);
            statement.executeUpdate();

            LOGGER.log(Level.INFO, "Updated premium status for user with google_user_id: {0}", GOOGLE_USER_ID);
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error updating premium status for user with google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error updating premium status", e);
        }
    }

    private Connection getConnection() throws SQLException {

        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private boolean userExists(Connection connection) throws SQLException {

        String checkSql = "SELECT COUNT(*) FROM users WHERE google_user_id = ?";

        try (PreparedStatement checkStmt = connection.prepareStatement(checkSql)) {

            checkStmt.setString(1, GOOGLE_USER_ID);
            ResultSet rs = checkStmt.executeQuery();
            rs.next();

            return rs.getInt(1) > 0;
        }
    }

    private void updateUserLastLoginDate(Connection connection) throws SQLException {

        String updateSql = "UPDATE users SET last_login_date = NOW() WHERE google_user_id = ?";

        try (PreparedStatement updateStmt = connection.prepareStatement(updateSql)) {

            updateStmt.setString(1, GOOGLE_USER_ID);
            updateStmt.executeUpdate();

            LOGGER.log(Level.INFO, "User with google_user_id: {0} last_login_date updated successfully", GOOGLE_USER_ID);
        }
    }

    private void insertNewUser(Connection connection) throws SQLException {

        String insertSql = "INSERT INTO users (google_user_id, email, last_name, first_name, user_created_date, last_login_date) " +
                "VALUES (?, ?, ?, ?, NOW(), NOW())";

        try (PreparedStatement insertStmt = connection.prepareStatement(insertSql)) {

            insertStmt.setString(1, GOOGLE_USER_ID);
            insertStmt.setString(2, email);
            insertStmt.setString(3, lastName);
            insertStmt.setString(4, firstName);
            insertStmt.executeUpdate();

            LOGGER.log(Level.INFO, "User with google_user_id: {0} inserted successfully", GOOGLE_USER_ID);
        }
    }
}