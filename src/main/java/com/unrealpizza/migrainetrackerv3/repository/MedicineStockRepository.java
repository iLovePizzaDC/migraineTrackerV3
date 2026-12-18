package com.unrealpizza.migrainetrackerv3.repository;

import com.unrealpizza.migrainetrackerv3.dto.MedicineStockDto;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

import java.sql.PreparedStatement;
import java.sql.Statement;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Repository
public class MedicineStockRepository {

    private static final Logger LOGGER = Logger.getLogger(MedicineStockRepository.class.getName());

    private static final RowMapper<MedicineStockDto> ROW_MAPPER = (rs, rowNum) -> {
        MedicineStockDto stock = new MedicineStockDto();
        stock.setId(rs.getString("stock_id"));
        stock.setMedicineId(rs.getString("medicine_id"));
        stock.setQuantity(rs.getInt("quantity"));
        stock.setLowStockAt(rs.getInt("low_stock_at"));
        return stock;
    };

    private final JdbcTemplate jdbcTemplate;

    public MedicineStockRepository(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<MedicineStockDto> collectByUser(Integer userId) {
        String sql = "SELECT stock_id, medicine_id, quantity, low_stock_at " +
                "FROM medicine_stock WHERE user_id = ? ORDER BY stock_id";

        return jdbcTemplate.query(sql, ROW_MAPPER, userId);
    }

    public MedicineStockDto insert(Integer userId, String medicineId, int quantity, int lowStockAt) {
        String sql = "INSERT INTO medicine_stock (user_id, medicine_id, quantity, low_stock_at) VALUES (?, ?, ?, ?)";
        KeyHolder keyHolder = new GeneratedKeyHolder();

        int rows = jdbcTemplate.update(connection -> {
            PreparedStatement ps = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            ps.setInt(1, userId);
            ps.setString(2, medicineId);
            ps.setInt(3, quantity);
            ps.setInt(4, lowStockAt);
            return ps;
        }, keyHolder);

        if (rows == 0) {
            LOGGER.log(Level.SEVERE, "Inserting medicine stock failed, no rows affected.");
            return null;
        }

        Number key = keyHolder.getKey();
        if (key == null) {
            LOGGER.log(Level.SEVERE, "Inserting medicine stock failed, no generated id.");
            return null;
        }

        String id = Long.toString(key.longValue());
        LOGGER.log(Level.INFO, "Inserted medicine stock {0} for user {1}", new Object[]{id, userId});

        MedicineStockDto stock = new MedicineStockDto();
        stock.setId(id);
        stock.setMedicineId(medicineId);
        stock.setQuantity(quantity);
        stock.setLowStockAt(lowStockAt);
        return stock;
    }

    public MedicineStockDto updateQuantity(Integer userId, String id, int quantity) {
        String sql = "UPDATE medicine_stock SET quantity = ? WHERE stock_id = ? AND user_id = ?";
        int rows = jdbcTemplate.update(sql, quantity, id, userId);

        if (rows == 0) {
            LOGGER.log(Level.INFO, "No medicine stock {0} for user {1}", new Object[]{id, userId});
            return null;
        }

        LOGGER.log(Level.INFO, "Updated medicine stock {0} quantity to {1}", new Object[]{id, quantity});
        return find(userId, id);
    }

    public MedicineStockDto findByUserAndMedicine(Integer userId, String medicineId) {
        String sql = "SELECT stock_id, medicine_id, quantity, low_stock_at " +
                "FROM medicine_stock WHERE user_id = ? AND medicine_id = ? ORDER BY stock_id";
        List<MedicineStockDto> stocks = jdbcTemplate.query(sql, ROW_MAPPER, userId, medicineId);

        return stocks.isEmpty() ? null : stocks.getFirst();
    }

    public boolean deleteById(Integer userId, String id) {
        String sql = "DELETE FROM medicine_stock WHERE stock_id = ? AND user_id = ?";
        int rows = jdbcTemplate.update(sql, id, userId);
        if (rows == 0) {
            LOGGER.log(Level.INFO, "No medicine stock {0} for user {1}", new Object[]{id, userId});
            return false;
        }

        LOGGER.log(Level.INFO, "Deleted medicine stock {0} for user {1}", new Object[]{id, userId});
        return true;
    }

    public void deleteByUserAndMedicine(Integer userId, String medicineId) {
        String sql = "DELETE FROM medicine_stock WHERE user_id = ? AND medicine_id = ?";
        int rows = jdbcTemplate.update(sql, userId, medicineId);
        LOGGER.log(Level.INFO, "Deleted {0} stock rows for user {1} and medicine {2}", new Object[]{rows, userId, medicineId});
    }

    public boolean existsByMedicineId(String medicineId) {
        String sql = "SELECT COUNT(*) FROM medicine_stock WHERE medicine_id = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, medicineId);

        return count != null && count > 0;
    }

    private MedicineStockDto find(Integer userId, String id) {
        String sql = "SELECT stock_id, medicine_id, quantity, low_stock_at " +
                "FROM medicine_stock WHERE stock_id = ? AND user_id = ?";
        List<MedicineStockDto> stocks = jdbcTemplate.query(sql, ROW_MAPPER, id, userId);

        return stocks.isEmpty() ? null : stocks.getFirst();
    }
}
