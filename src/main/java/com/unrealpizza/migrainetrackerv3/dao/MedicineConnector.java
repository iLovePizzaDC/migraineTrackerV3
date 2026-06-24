package com.unrealpizza.migrainetrackerv3.dao;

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
public class MedicineConnector {

    private static final Logger LOGGER = Logger.getLogger(MedicineConnector.class.getName());
    private final JdbcTemplate jdbcTemplate;

    public MedicineConnector(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer insertMedicine(String name, String abbreviation, String type) {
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
        Integer medicineId = (key != null) ? key.intValue() : null;

        LOGGER.log(Level.INFO, "Inserted medicine with ID: {0}", medicineId);

        return medicineId;
    }

    public Integer getMedicineIdIfExists(String name, String abbreviation, String type) {
        String sql = "SELECT medicine_id, name, abbreviation, type FROM medicines WHERE abbreviation = ?";

        List<MedicineDto> medicines = jdbcTemplate.query(sql,
                (rs, rowNum) -> {
                    MedicineDto m = new MedicineDto();
                    m.setMedicineId(rs.getInt("medicine_id"));
                    m.setName(rs.getString("name"));
                    m.setAbbreviation(rs.getString("abbreviation"));
                    m.setType(rs.getString("type"));
                    return m;
                }, abbreviation);

        if (medicines.isEmpty()) {
            return 0;
        }

        MedicineDto existing = medicines.getFirst();

        if (!existing.getName().equals(name)) {
            LOGGER.warning("Abbreviation exists but with a different name. Returning 0.");
            return 0;
        }

        if (!existing.getType().equals(type)) {
            LOGGER.warning("Abbreviation exists but with a different type. Conflict detected.");
            return null;
        }

        Integer foundMedicine = existing.getMedicineId();
        LOGGER.log(Level.INFO, "Medicine (ID: {0}) found", foundMedicine);

        return foundMedicine;
    }

    public Integer getMedicineIdByAbbreviation(String abbreviation) {
        String sql = "SELECT medicine_id FROM medicines WHERE abbreviation = ?";
        List<Integer> ids = jdbcTemplate.query(sql, (rs, rowNum) -> rs.getInt("medicine_id"), abbreviation);

        Integer foundMedicineId = ids.isEmpty() ? null : ids.getFirst();

        if (foundMedicineId == null) {
            LOGGER.log(Level.INFO, "No medicine found for abbreviation '{0}'", abbreviation);
        } else {
            LOGGER.log(
                    Level.INFO, "Medicine (ID: {0}) found for abbreviation '{1}'",
                    new Object[]{foundMedicineId, abbreviation}
            );
        }

        return foundMedicineId;
    }

    public MedicineDto getMedicine(String abbreviation) {
        String sql = "SELECT medicine_id, name, abbreviation, type FROM medicines WHERE abbreviation = ?";
        List<MedicineDto> medicines = jdbcTemplate.query(sql, (rs, rowNum) -> {
            MedicineDto m = new MedicineDto();
            m.setMedicineId(rs.getInt("medicine_id"));
            m.setName(rs.getString("name"));
            m.setAbbreviation(rs.getString("abbreviation"));
            m.setType(rs.getString("type"));

            return m;
        }, abbreviation);

        MedicineDto foundMedicine = medicines.isEmpty() ? new MedicineDto() : medicines.getFirst();

        if (medicines.isEmpty()) {
            LOGGER.log(Level.INFO, "No medicine found for abbreviation '{0}'", abbreviation);
        } else {
            LOGGER.log(
                    Level.INFO, "Medicine (ID: {0}) found for abbreviation '{1}'",
                    new Object[]{
                            foundMedicine.getMedicineId(),
                            abbreviation
                    }
            );
        }

        return foundMedicine;
    }

    public void deleteMedicine(int medicineId) {
        String sql = "DELETE FROM medicines WHERE medicine_id = ?";
        jdbcTemplate.update(sql, medicineId);

        LOGGER.log(Level.INFO, "Successfully deleted medicine (ID: {0}) from medicines table", medicineId);
    }

    public List<MedicineDto> getMohMedicines() {
        String sql = "SELECT medicine_id, name, abbreviation, type FROM medicines WHERE type = 'painkiller' OR type = 'migraine-painkiller'";

        return jdbcTemplate.query(sql, (rs, rowNum) -> {
            MedicineDto m = new MedicineDto();
            m.setMedicineId(rs.getInt("medicine_id"));
            m.setName(rs.getString("name"));
            m.setAbbreviation(rs.getString("abbreviation"));
            m.setType(rs.getString("type"));

            return m;
        });
    }
}
