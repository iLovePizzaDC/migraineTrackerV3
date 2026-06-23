package com.unrealpizza.migrainetrackerv3.dao.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Medicine;
import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserMedicineConnector {
    private static final Logger LOGGER = Logger.getLogger(UserMedicineConnector.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public UserMedicineConnector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void updateUserMedicines(int medicineId, Integer userId) {
        String sql = "INSERT INTO user_medicines (user_id, medicine_id) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), medicine_id = VALUES(medicine_id)";
        jdbcTemplate.update(sql, userId, medicineId);
        LOGGER.log(Level.INFO, "Updated medicine {0} for user {1}", new Object[]{medicineId, userId});
    }

    public void deleteUserMedicine(int medicineId, Integer userId) {
        String sql = "DELETE FROM user_medicines WHERE user_id = ? AND medicine_id = ?";
        jdbcTemplate.update(sql, userId, medicineId);
        LOGGER.log(Level.INFO, "Deleted medicine {0} for user {1}", new Object[]{medicineId, userId});
    }

    public List<Medicine> collectUserMedicines(Integer userId) {
        String sql = "SELECT md.abbreviation, md.name, md.type " +
                "FROM user_medicines um " +
                "JOIN medicines md ON um.medicine_id = md.medicine_id " +
                "WHERE um.user_id = ?";

        RowMapper<Medicine> rowMapper = (rs, rowNum) -> {
            Medicine m = new MedicineVo();
            m.setAbbreviation(rs.getString("abbreviation"));
            m.setName(rs.getString("name"));
            m.setType(rs.getString("type"));
            return m;
        };

        List<Medicine> medicines = jdbcTemplate.query(sql, rowMapper, userId);
        LOGGER.log(Level.INFO, "Fetched {0} medicines for user {1}", new Object[]{medicines.size(), userId});
        return medicines;
    }

    public boolean existsMedicineIdInUserMedicines(int medicineId) {
        String sql = "SELECT COUNT(*) FROM user_medicines WHERE medicine_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, medicineId);
        return count > 0;
    }
}
