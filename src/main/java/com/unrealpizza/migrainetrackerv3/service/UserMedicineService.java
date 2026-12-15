package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.repository.UserMedicineRepository;
import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.logging.Logger;

@Service
public class UserMedicineService {

    private static final Logger LOGGER = Logger.getLogger(UserMedicineService.class.getName());
    private final MedicineRepository medicineRepository;
    private final UserMedicineRepository userMedicineRepository;

    public UserMedicineService(MedicineRepository medicineRepository, UserMedicineRepository userMedicineRepository) {
        this.medicineRepository = medicineRepository;
        this.userMedicineRepository = userMedicineRepository;
    }

    public boolean insertMedicine(String name, String abbreviation, String type, Integer userId) {
        String abbreviationLowerCase = abbreviation.toLowerCase();
        Integer medicineId = medicineRepository.getMedicineIdIfExistsAndMatches(name, abbreviationLowerCase, type);

        if (medicineId < 0) {
            LOGGER.warning("Conflict: abbreviation '" + abbreviation + "' exists with different data");
            return false;
        }

        if (medicineId == 0) {
            medicineId = medicineRepository.insertMedicine(name, abbreviationLowerCase, type);
            if (medicineId == null) return false;
        }

        userMedicineRepository.updateUserMedicines(medicineId, userId);
        return true;
    }

    public void deleteMedicine(String abbreviation, Integer userId) {
        String abbreviationLowerCase = abbreviation.toLowerCase();
        Integer medicineId = medicineRepository.getMedicineIdByAbbreviation(abbreviationLowerCase);

        if (medicineId != null && medicineId > 0) {
            userMedicineRepository.deleteUserMedicine(medicineId, userId);
            boolean existsMedicineIdInUserMedicines = userMedicineRepository.existsMedicineIdInUserMedicines(medicineId);

            if (!existsMedicineIdInUserMedicines) {
                medicineRepository.deleteMedicine(medicineId);
            }
        }
    }

    public List<MedicineDto> collectMedicine(Integer userId) {

        return userMedicineRepository.collectUserMedicines(userId);
    }
}
