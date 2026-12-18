package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.MedicineStockDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockQuantityDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockRequestDto;
import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.repository.MedicineStockRepository;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

@Service
public class MedicineStockService {

    private final MedicineRepository medicineRepository;
    private final MedicineStockRepository medicineStockRepository;

    public MedicineStockService(MedicineRepository medicineRepository, MedicineStockRepository medicineStockRepository) {
        this.medicineRepository = medicineRepository;
        this.medicineStockRepository = medicineStockRepository;
    }

    public List<MedicineStockDto> collect(Integer userId) {
        return medicineStockRepository.collectByUser(userId);
    }

    public void applyTakenDifference(Integer userId, List<String> previous, List<String> next) {
        Map<String, Integer> before = count(previous);
        Map<String, Integer> after = count(next);
        Set<String> abbreviations = new HashSet<>();
        abbreviations.addAll(before.keySet());
        abbreviations.addAll(after.keySet());

        for (String abbreviation : abbreviations) {
            int takenDifference = after.getOrDefault(abbreviation, 0) - before.getOrDefault(abbreviation, 0);
            if (takenDifference == 0) {
                continue;
            }
            adjust(userId, abbreviation, takenDifference);
        }
    }

    public MedicineStockDto create(Integer userId, MedicineStockRequestDto request) {
        if (request == null) {
            throw new IllegalArgumentException("Stock is required");
        }

        String medicineId = request.getMedicineId() == null ? "" : request.getMedicineId().trim();
        if (isNotNumericId(medicineId)) {
            throw new IllegalArgumentException("Medicine id is required");
        }
        if (request.getQuantity() == null || request.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity must be 0 or greater");
        }
        if (request.getLowStockAt() == null || request.getLowStockAt() < 0) {
            throw new IllegalArgumentException("Low stock threshold must be 0 or greater");
        }
        if (!medicineRepository.existsById(medicineId)) {
            throw new IllegalArgumentException("Medicine not found");
        }

        MedicineStockDto created = medicineStockRepository.insert(
                userId,
                medicineId,
                request.getQuantity(),
                request.getLowStockAt()
        );
        if (created == null) {
            throw new IllegalArgumentException("Could not create stock");
        }

        return created;
    }

    public MedicineStockDto updateQuantity(Integer userId, String id, MedicineStockQuantityDto request) {
        if (request == null || request.getQuantity() == null || request.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity must be 0 or greater");
        }
        if (isNotNumericId(id)) {
            return null;
        }

        return medicineStockRepository.updateQuantity(userId, id, request.getQuantity());
    }

    public boolean delete(Integer userId, String id) {
        if (isNotNumericId(id)) {
            return false;
        }

        return medicineStockRepository.deleteById(userId, id);
    }

    private void adjust(Integer userId, String abbreviation, int takenDifference) {
        String medicineId = medicineRepository.getMedicineIdByAbbreviation(abbreviation);
        if (medicineId == null) {
            return;
        }

        MedicineStockDto stock = medicineStockRepository.findByUserAndMedicine(userId, medicineId);
        if (stock == null) {
            return;
        }

        int quantity = stock.getQuantity() - takenDifference;
        if (quantity < 0) {
            quantity = 0;
        }
        if (quantity == stock.getQuantity()) {
            return;
        }

        medicineStockRepository.updateQuantity(userId, stock.getId(), quantity);
    }

    private static Map<String, Integer> count(List<String> abbreviations) {
        Map<String, Integer> counts = new HashMap<>();
        if (abbreviations == null) {
            return counts;
        }

        for (String abbreviation : abbreviations) {
            if (abbreviation == null) {
                continue;
            }
            String normalized = abbreviation.trim().toLowerCase(Locale.ROOT);
            if (normalized.isEmpty() || normalized.equals("none")) {
                continue;
            }
            counts.merge(normalized, 1, Integer::sum);
        }

        return counts;
    }

    private static boolean isNotNumericId(String id) {
        if (id == null || id.isEmpty() || id.charAt(0) == '0') {
            return true;
        }

        try {
            long value = Long.parseLong(id);
            return value <= 0 || value > Integer.MAX_VALUE;
        } catch (NumberFormatException ex) {
            return true;
        }
    }
}
