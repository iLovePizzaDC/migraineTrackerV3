package com.unrealpizza.migrainetrackerv3.dao.impl;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

public class OrderConnector {

    private static final Logger LOGGER = Logger.getLogger(OrderConnector.class.getName());
    private static final String DB_URL = "jdbc:mariadb://localhost:3306/MigraineTracker";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "alHi5921niBe";
    private final String GOOGLE_USER_ID;
    private final UserCollector userCollector;

    public OrderConnector(String googleUserId) {

        this.GOOGLE_USER_ID = googleUserId;
        this.userCollector = new UserCollector(googleUserId);
    }

    public void insertOrder(Integer planId, String subscriptionId) {
        Optional<Integer> userIdOpt = getUserId();

        if (userIdOpt.isEmpty()) {

            LOGGER.log(Level.WARNING, "Unable to insert order. No user found for Google User ID: {0}", GOOGLE_USER_ID);

            return;
        }

        Integer userId = userIdOpt.get();
        String sql = "INSERT INTO orders (order_date, plan_id, user_id, subscription_id) VALUES (NOW(), ?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setInt(1, planId);
            pstmt.setInt(2, userId);
            pstmt.setString(3, subscriptionId);
            pstmt.executeUpdate();

            LOGGER.log(Level.INFO, "Order successfully inserted for Google User ID: {0}, User ID: {1}", new Object[]{GOOGLE_USER_ID, userId});
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error inserting order for Google User ID: {0}, User ID: {1}", new Object[]{GOOGLE_USER_ID, userId});

            throw new RuntimeException("Error inserting order", e);
        }
    }

    private Connection getConnection() throws SQLException {

        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    private Optional<Integer> getUserId() {

        Integer userId = userCollector.getUserIdByGoogleUserId();

        if (userId == null) {

            LOGGER.log(Level.WARNING, "No user found for Google User ID: {0}", GOOGLE_USER_ID);

            return Optional.empty();
        }

        return Optional.of(userId);
    }
}