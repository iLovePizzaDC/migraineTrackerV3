package com.unrealpizza.migrainetrackerv3.dao.impl;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class OrderConnector {
    private static final Logger LOGGER = Logger.getLogger(OrderConnector.class.getName());
    private final JdbcTemplate jdbcTemplate;
    private final UserCollector userCollector;

    public OrderConnector(JdbcTemplate jdbcTemplate, UserCollector userCollector) {
        this.jdbcTemplate = jdbcTemplate;
        this.userCollector = userCollector;
    }

    public void insertOrder(String googleUserId, Integer planId, String subscriptionId) {
        Optional<Integer> userIdOpt = getUserId(googleUserId);

        if (userIdOpt.isEmpty()) {
            LOGGER.log(Level.WARNING, "Unable to insert order. No user found for Google User ID: {0}", googleUserId);
            return;
        }

        Integer userId = userIdOpt.get();
        String sql = "INSERT INTO orders (order_date, plan_id, user_id, subscription_id) VALUES (NOW(), ?, ?, ?)";

        try {
            jdbcTemplate.update(sql, planId, userId, subscriptionId);
            LOGGER.log(Level.INFO, "Order successfully inserted for Google User ID: {0}, User ID: {1}", new Object[]{googleUserId, userId});
        } catch (Exception e) {
            LOGGER.log(Level.SEVERE, "Error inserting order for Google User ID: {0}, User ID: {1}", new Object[]{googleUserId, userId});
            throw new RuntimeException("Error inserting order", e);
        }
    }

    private Optional<Integer> getUserId(String googleUserId) {
        Optional<Integer> userId = userCollector.getUserIdByGoogleUserId(googleUserId);
        if (userId.isEmpty()) {
            LOGGER.log(Level.WARNING, "No user found for Google User ID: {0}", googleUserId);
            return Optional.empty();
        }
        return userId;
    }
}