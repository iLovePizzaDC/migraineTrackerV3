package com.unrealpizza.migrainetrackerv3.repository;

import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class MedicineRepository {

    private static final Logger LOGGER = Logger.getLogger(MedicineRepository.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public MedicineRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public String insertMedicine(String name, String abbreviation, String type) {
        if (name == null || name.isEmpty() ||
                abbreviation == null || abbreviation.isEmpty() ||
                type == null || type.isEmpty()) {

            LOGGER.log(Level.WARNING, "Insert failed: name, abbreviation, or type is null/empty.");

            return null;
        }

        String sql = "INSERT INTO medicines (name, abbreviation, type) VALUES (?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setString(1, name);
            ps.setString(2, abbreviation);
            ps.setString(3, type);

            return ps;
        }, keyHolder);

        if (rows == 0) {
            LOGGER.log(Level.SEVERE, "Inserting medicine failed, no rows affected.");

            return null;
        }

        Number key = keyHolder.getKey();
        String id = (key != null) ? Long.toString(key.longValue()) : null;

        LOGGER.log(Level.INFO, "Inserted medicine with ID: {0}", id);

        return id;
    }

    public String getMedicineIdByAbbreviation(String abbreviation) {
        String sql = "SELECT medicine_id FROM medicines WHERE abbreviation = ?";
        List<String> ids = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getString("medicine_id"), abbreviation);

        String foundId = ids.isEmpty() ? null : ids.getFirst();
        if (foundId == null) {
            LOGGER.log(Level.INFO, "No medicine found for abbreviation '{0}'", abbreviation);
        }

        return foundId;
    }

    public MedicineDto getMedicine(String abbreviation) {
        String sql = "SELECT medicine_id, name, abbreviation, type FROM medicines WHERE abbreviation = ?";
        List<MedicineDto> medicines = jdbcTemplate.query(sql, (rs, rowNum) -> {
            MedicineDto m = new MedicineDto();
            m.setId(rs.getString("medicine_id"));
            m.setName(rs.getString("name"));
            m.setAbbreviation(rs.getString("abbreviation"));
            m.setType(rs.getString("type"));

            return m;
        }, abbreviation);

        if (medicines.isEmpty()) {
            LOGGER.log(Level.INFO, "No medicine found for abbreviation '{0}'", abbreviation);
            
            return null;
        }

        return medicines.getFirst();
    }

    public boolean existsById(String id) {
        String sql = "SELECT COUNT(*) FROM medicines WHERE medicine_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, id);

        return count != null && count > 0;
    }

    public void deleteMedicine(String id) {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        jdbcTemplate.update(sql, id);

        LOGGER.log(Level.INFO, "Successfully deleted medicine (ID: {0}) from medicines table", id);
    }

    public List<MedicineDto> getMohMedicines() {
        String sql = "SELECT medicine_id, name, abbreviation, type FROM medicines WHERE type = 'painkiller' OR type = 'migraine-painkiller'";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            MedicineDto m = new MedicineDto();
            m.setId(rs.getString("medicine_id"));
            m.setName(rs.getString("name"));
            m.setAbbreviation(rs.getString("abbreviation"));
            m.setType(rs.getString("type"));

            return m;
        });
    }
}
