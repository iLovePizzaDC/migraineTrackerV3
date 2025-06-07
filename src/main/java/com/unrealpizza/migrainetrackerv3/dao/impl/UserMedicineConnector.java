package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;

import java.sql.*;
import java.util.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class UserMedicineConnector {

    private static final Logger LOGGER = Logger.getLogger(UserMedicineConnector.class.getName());
    private static final String DB_URL = "jdbc:mariadb://localhost:3306/MigraineTracker";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "alHi5921niBe";
    private final String GOOGLE_USER_ID;
    private final UserCollector userCollector;

    public UserMedicineConnector(String googleUserId) {

        this.GOOGLE_USER_ID = googleUserId;
        this.userCollector = new UserCollector(googleUserId);
    }

    public void updateUserMedicines(int medicineId) {

        LOGGER.log(Level.INFO, "Starting updateUserMedicines for Google User ID: {0} and Medicine ID: {1}", new Object[]{GOOGLE_USER_ID, medicineId});

        Optional<Integer> userIdOpt = getUserId();

        if (userIdOpt.isEmpty()) {

            return;
        }

        Integer userId = userIdOpt.get();
        String sql = "INSERT INTO user_medicines (user_id, medicine_id) " +
                "VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE " +
                "user_id = VALUES(user_id), " +
                "medicine_id = VALUES(medicine_id)";

        try (Connection connection = getConnection();
             PreparedStatement pstmt = connection.prepareStatement(sql)) {

            pstmt.setInt(1, userId);
            pstmt.setInt(2, medicineId);
            pstmt.executeUpdate();

            LOGGER.log(Level.INFO, "Successfully executed updateUserMedicines for User ID: {0} and Medicine ID: {1}", new Object[]{userId, medicineId});

        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error executing updateUserMedicines for User ID: " + userId + " and Medicine ID: " + medicineId, e);

            throw new RuntimeException("Error updating user medicines", e);
        }
    }

    public void deleteUserMedicine(int medicineId) {

        LOGGER.log(Level.INFO, "Starting deleteUserMedicine for Google User ID: {0} and Medicine ID: {1}", new Object[]{GOOGLE_USER_ID, medicineId});

        Optional<Integer> userIdOpt = getUserId();

        if (userIdOpt.isEmpty()) {

            return;
        }

        Integer userId = userIdOpt.get();
        String deleteUserMedicineSql = "DELETE FROM user_medicines WHERE user_id = ? AND medicine_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement pstmt = connection.prepareStatement(deleteUserMedicineSql)) {

                pstmt.setInt(1, userId);
                pstmt.setInt(2, medicineId);
                pstmt.executeUpdate();

                LOGGER.log(Level.INFO, "Successfully executed deleteUserMedicine for User ID: {0} and Medicine ID: {1}", new Object[]{userId, medicineId});
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error executing deleteUserMedicine for User ID: " + userId + " and Medicine ID: " + medicineId, e);

            throw new RuntimeException("Error removing user medicine", e);
        }
    }

    public List<MedicineVo> collectUserMedicines() {

        Optional<Integer> userIdOpt = getUserId();

        if (userIdOpt.isEmpty()) {

            return null;
        }

        Integer userId = userIdOpt.get();

        List<MedicineVo> medicines = new ArrayList<>();
        String sql = "SELECT md.abbreviation, md.name, md.type " +
                "FROM users u " +
                "JOIN user_medicines um ON u.user_id = um.user_id " +
                "JOIN medicines md ON um.medicine_id = md.medicine_id " +
                "WHERE u.user_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, userId);
            LOGGER.log(Level.INFO, "Executing query to fetch medicines for user_id: {0}", userId);

            try (ResultSet resultSet = statement.executeQuery()) {

                while (resultSet.next()) {

                    String abbreviation = resultSet.getString("abbreviation");
                    String medicineName = resultSet.getString("name");
                    String medicineType = resultSet.getString("type");

                    MedicineVo medicine = new MedicineVo();
                    medicine.setAbbreviation(abbreviation);
                    medicine.setName(medicineName);
                    medicine.setType(medicineType);

                    medicines.add(medicine);
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error fetching medicines for user_id: " + userId, e);

            throw new RuntimeException("Error fetching medicines", e);
        }

        return medicines;
    }

    public boolean existsMedicineIdInUserMedicines(int medicineId) {

        String sql = "SELECT COUNT(*) FROM user_medicines WHERE medicine_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setInt(1, medicineId);
            ResultSet rs = statement.executeQuery();

            return !rs.next() || rs.getInt(1) != 0;
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error executing deleteUserMedicine for Medicine ID: " + medicineId, e);

            throw new RuntimeException("Error selecting Medicine ID in user medicines", e);        }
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