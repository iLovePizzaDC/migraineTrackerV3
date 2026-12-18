package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.repository.MedicineStockRepository;
import com.unrealpizza.migrainetrackerv3.repository.UserMedicineRepository;
import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.logging.Logger;

@Service
public class UserMedicineService {

    private static final Logger LOGGER = Logger.getLogger(UserMedicineService.class.getName());
    private final MedicineRepository medicineRepository;
    private final UserMedicineRepository userMedicineRepository;
    private final MedicineStockRepository medicineStockRepository;

    public UserMedicineService(MedicineRepository medicineRepository,
                               UserMedicineRepository userMedicineRepository,
                               MedicineStockRepository medicineStockRepository) {
        this.medicineRepository = medicineRepository;
        this.userMedicineRepository = userMedicineRepository;
        this.medicineStockRepository = medicineStockRepository;
    }

    public MedicineDto insertMedicine(String name, String abbreviation, String type, Integer userId) {
        String abbreviationLowerCase = abbreviation.toLowerCase();
        MedicineDto existing = medicineRepository.getMedicine(abbreviationLowerCase);

        String id;
        if (existing == null || existing.getId() == null) {
            id = medicineRepository.insertMedicine(name, abbreviationLowerCase, type);
            if (id == null) return null;
        } else if (!existing.getName().equals(name) || !existing.getType().equals(type)) {
            LOGGER.warning("Conflict: abbreviation '" + abbreviation + "' exists with different data");
            return null;
        } else {
            id = existing.getId();
        }

        userMedicineRepository.updateUserMedicines(id, userId);

        if (existing != null && existing.getId() != null) {
            return existing;
        }

        MedicineDto created = new MedicineDto();
        created.setId(id);
        created.setName(name);
        created.setAbbreviation(abbreviationLowerCase);
        created.setType(type);
        return created;
    }

    @Transactional
    public void deleteMedicine(String abbreviation, Integer userId) {
        String medicineId = medicineRepository.getMedicineIdByAbbreviation(abbreviation.toLowerCase());
        if (medicineId == null) {
            return;
        }

        medicineStockRepository.deleteByUserAndMedicine(userId, medicineId);
        userMedicineRepository.deleteUserMedicine(medicineId, userId);

        boolean stillUsed = userMedicineRepository.existsMedicineIdInUserMedicines(medicineId)
                || medicineStockRepository.existsByMedicineId(medicineId);
        if (stillUsed) {
            return;
        }

        medicineRepository.deleteMedicine(medicineId);
    }

    public List<MedicineDto> collectMedicine(Integer userId) {

        return userMedicineRepository.collectUserMedicines(userId);
    }
}
