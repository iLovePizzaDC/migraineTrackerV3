package com.unrealpizza.migrainetrackerv3.repository;

import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class UserMedicineRepository {

    private static final Logger LOGGER = Logger.getLogger(UserMedicineRepository.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public UserMedicineRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public void updateUserMedicines(int medicineId, Integer userId) {
        String sql = "INSERT INTO user_medicines (user_id, medicine_id) VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE user_id = VALUES(user_id), medicine_id = VALUES(medicine_id)";
        jdbcTemplate.update(sql, userId, medicineId);
        LOGGER.log(Level.INFO, "Updated medicine (ID: {0}) for user {1}", new Object[]{medicineId, userId});
    }

    public void deleteUserMedicine(int medicineId, Integer userId) {
        String sql = "DELETE FROM user_medicines WHERE user_id = ? AND medicine_id = ?";
        jdbcTemplate.update(sql, userId, medicineId);
        LOGGER.log(Level.INFO, "Deleted medicine (ID: {0}) for user {1}", new Object[]{medicineId, userId});
    }

    public List<MedicineDto> collectUserMedicines(Integer userId) {
        String sql = "SELECT md.medicine_id, md.abbreviation, md.name, md.type " +
                "FROM user_medicines um " +
                "JOIN medicines md ON um.medicine_id = md.medicine_id " +
                "WHERE um.user_id = ?";

        RowMapper<MedicineDto> rowMapper = (rs, rowNum) -> {
            MedicineDto m = new MedicineDto();
            m.setMedicineId(rs.getInt("medicine_id"));
            m.setAbbreviation(rs.getString("abbreviation"));
            m.setName(rs.getString("name"));
            m.setType(rs.getString("type"));

            return m;
        };

        return jdbcTemplate.query(sql, rowMapper, userId);
    }

    public boolean existsMedicineIdInUserMedicines(int medicineId) {
        String sql = "SELECT COUNT(*) FROM user_medicines WHERE medicine_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, medicineId);

        return count != null && count > 0;
    }
}