package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dao.MedicineConnector;
import com.unrealpizza.migrainetrackerv3.dao.UserMedicineConnector;
import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.logging.Logger;

@Service
public class UserMedicineService {

    private static final Logger LOGGER = Logger.getLogger(UserMedicineService.class.getName());
    private final MedicineConnector medicineConnector;
    private final UserMedicineConnector userMedicineConnector;

    public UserMedicineService(MedicineConnector medicineConnector, UserMedicineConnector userMedicineConnector) {
        this.medicineConnector = medicineConnector;
        this.userMedicineConnector = userMedicineConnector;
    }

    public boolean insertMedicine(String name, String abbreviation, String type, Integer userId) {
        String abbreviationLowerCase = abbreviation.toLowerCase();
        Integer medicineId = medicineConnector.getMedicineIdIfExistsAndMatches(name, abbreviationLowerCase, type);

        if (medicineId < 0) {
            LOGGER.warning("Conflict: abbreviation '" + abbreviation + "' exists with different data");
            return false;
        }

        if (medicineId == 0) {
            medicineId = medicineConnector.insertMedicine(name, abbreviationLowerCase, type);
            if (medicineId == null) return false;
        }

        userMedicineConnector.updateUserMedicines(medicineId, userId);
        return true;
    }

    public void deleteMedicine(String abbreviation, Integer userId) {
        String abbreviationLowerCase = abbreviation.toLowerCase();
        Integer medicineId = medicineConnector.getMedicineIdByAbbreviation(abbreviationLowerCase);

        if (medicineId != null && medicineId > 0) {
            userMedicineConnector.deleteUserMedicine(medicineId, userId);
            boolean existsMedicineIdInUserMedicines = userMedicineConnector.existsMedicineIdInUserMedicines(medicineId);

            if (!existsMedicineIdInUserMedicines) {
                medicineConnector.deleteMedicine(medicineId);
            }
        }
    }

    public List<MedicineDto> collectMedicine(Integer userId) {

        return userMedicineConnector.collectUserMedicines(userId);
    }
}
