package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;

import java.sql.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class MedicineConnector {

    private static final String DB_URL = "jdbc:mariadb://localhost:3306/MigraineTracker";
    private static final String DB_USER = "admin";
    private static final String DB_PASSWORD = "alHi5921niBe";
    private static final Logger LOGGER = Logger.getLogger(MedicineConnector.class.getName());

    private final String abbreviation;
    private String name = null;
    private String type;

    public MedicineConnector(String abbreviation) {

        this.abbreviation = abbreviation;
    }

    public MedicineConnector(String abbreviation, String name) {

        this.abbreviation = abbreviation;
        this.name = name;
    }

    public MedicineConnector(String abbreviation, String name, String type) {

        this.abbreviation = abbreviation;
        this.name = name;
        this.type = type;
    }

    public Integer insertMedicine() {

        if (name == null || name.isEmpty() ||
                abbreviation == null || abbreviation.isEmpty() ||
                type == null || type.isEmpty()) {

            LOGGER.log(Level.WARNING, "Insert failed: name, abbreviation, or type is null/empty.");

            return null;
        }

        String sql = "INSERT INTO medicines (name, abbreviation, type) VALUES (?, ?, ?)";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            statement.setString(1, name);
            statement.setString(2, abbreviation);
            statement.setString(3, type);

            int affectedRows = statement.executeUpdate();

            if (affectedRows == 0) {
                LOGGER.log(Level.SEVERE, "Inserting medicine failed, no rows affected.");

                return null;
            }

            try (ResultSet generatedKeys = statement.getGeneratedKeys()) {

                if (generatedKeys.next()) {

                    Integer medicineId = generatedKeys.getInt(1);
                    LOGGER.log(Level.INFO, "Inserted medicine with ID: {0}", medicineId);

                    return medicineId;
                } else {

                    LOGGER.log(Level.SEVERE, "Inserting medicine failed, no ID obtained.");

                    return null;
                }
            }
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "SQL Error: " + e);

            return null;
        }
    }

    public Integer getMedicineIdIfExists() {

        String sql = "SELECT medicine_id, name, type FROM medicines WHERE abbreviation = ?";

        try (Connection connection = getConnection()) {

            if (connection == null) {

                LOGGER.severe("Database connection is null.");
                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setString(1, abbreviation);
                LOGGER.info("Executing: " + sql);

                try (ResultSet resultSet = statement.executeQuery()) {

                    if (resultSet.next()) {

                        Integer medicineId = resultSet.getObject("medicine_id", Integer.class);
                        String existingName = resultSet.getString("name");
                        String existingType = resultSet.getString("type");

                        if (!existingName.equals(name)) {

                            LOGGER.warning("Abbreviation exists but with a different name. Returning 0.");
                            return 0;
                        }

                        if (!existingType.equals(type)) {

                            LOGGER.warning("Abbreviation already exists but with a different type. Conflict detected.");
                            return null;
                        }

                        return medicineId;
                    }
                }
            }

            return 0;
        } catch (SQLException e) {

            LOGGER.severe("SQL Error: " + e.getMessage());
            return null;
        }
    }

    public Integer getMedicineIdByAbbreviation() {

        String sqlFindByAbbreviation = "SELECT medicine_id FROM medicines WHERE abbreviation = ?";

        try (Connection connection = getConnection()) {

            if (connection == null) {

                LOGGER.severe("Database connection is null.");

                return null;
            }

            try (PreparedStatement statement = connection.prepareStatement(sqlFindByAbbreviation)) {

                statement.setString(1, abbreviation);
                LOGGER.info("Executing: " + sqlFindByAbbreviation);

                try (ResultSet resultSet = statement.executeQuery()) {

                    if (resultSet.next()) {

                        return resultSet.getObject("medicine_id", Integer.class);
                    }
                }
            }

            return null;
        } catch (SQLException e) {

            LOGGER.severe("SQL Error: " + e.getMessage());

            return null;
        }
    }

    public MedicineVo getMedicine() {

        String sql = "SELECT name, abbreviation, type FROM medicines WHERE abbreviation = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, abbreviation);

            try (ResultSet resultSet = statement.executeQuery()) {

                if (resultSet.next()) {

                    MedicineVo medicine = new MedicineVo();

                    medicine.setName(resultSet.getString("name"));
                    medicine.setAbbreviation(resultSet.getString("abbreviation"));
                    medicine.setType(resultSet.getString("type"));

                    return medicine;
                }
            }
        } catch (SQLException e) {

            LOGGER.severe("SQL Error: " + e.getMessage());
        }

        return new MedicineVo();
    }

    public void deleteMedicine(int medicineId) {

        String sql = "DELETE FROM medicines WHERE medicine_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

                statement.setInt(1, medicineId);
                statement.executeUpdate();

                LOGGER.log(Level.INFO, "Successfully deleted Medicine ID: {0} from medicines table", new Object[]{medicineId});
        } catch (SQLException e) {

            LOGGER.log(Level.SEVERE, "Error executing deleteUserMedicine for Medicine ID: " + medicineId, e);

            throw new RuntimeException("Error removing medicine", e);
        }
    }

    private Connection getConnection() throws SQLException {

        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }
}