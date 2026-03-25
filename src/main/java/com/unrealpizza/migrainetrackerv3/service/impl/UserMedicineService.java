package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.MedicineConnector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserMedicineConnector;
import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class UserMedicineService {
    private final MedicineConnector medicineConnector;
    private final UserMedicineConnector userMedicineConnector;

    public UserMedicineService(MedicineConnector medicineConnector, UserMedicineConnector userMedicineConnector) {
        this.medicineConnector = medicineConnector;
        this.userMedicineConnector = userMedicineConnector;
    }

    public boolean insertMedicine(String name, String abbreviation, String type, Integer userId) {
        String abbreviationLowerCase = abbreviation.toLowerCase();
        Integer medicineId = medicineConnector.getMedicineIdIfExists(name, abbreviationLowerCase, type);

        if (medicineId == null) {
            return false;
        }

        if (medicineId == 0) {
            medicineId = medicineConnector.insertMedicine(name, abbreviationLowerCase, type);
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

    public List<MedicineVo> collectMedicine(Integer userId) {
        return userMedicineConnector.collectUserMedicines(userId);
    }
}
