package com.unrealpizza.migrainetrackerv3.dao.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserInserter {

    private static final String DB_URL = "jdbc:mysql://localhost:3306/MigraineTracker";
    private static final String DB_USER = "root";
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

    public void insertUser() {

        String sql = "INSERT INTO users (google_user_id, email, last_name, first_name, user_created_date, last_login_date) " +
                "VALUES (?, ?, ?, ?, NOW(), NOW())";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            setStatementParameters(statement);
            statement.executeUpdate();

            LOGGER.log(Level.INFO, "User with google_user_id: {0} inserted successfully", GOOGLE_USER_ID);
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error inserting user with google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error inserting user", e);
        }
    }

    public void updateLastLoginDate() {

        String sql = "UPDATE users SET last_login_date = NOW() WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, GOOGLE_USER_ID);
            statement.executeUpdate();

            LOGGER.log(Level.INFO, "Updated last login date for user with google_user_id: {0}", GOOGLE_USER_ID);
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error updating last login date for user with google_user_id: " + GOOGLE_USER_ID, e);

            throw new RuntimeException("Error updating last login date", e);
        }
    }

    public void updatePremiumStatus(boolean oldStatus) {

        String sql = "UPDATE users SET isPremiumActive = ? WHERE google_user_id = ?";

        try (Connection connection = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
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

    private void setStatementParameters(PreparedStatement statement) throws SQLException {

        statement.setString(1, GOOGLE_USER_ID);
        statement.setString(2, email);
        statement.setString(3, lastName);
        statement.setString(4, firstName);
    }
}