package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.MedicineConnector;
import com.unrealpizza.migrainetrackerv3.dao.impl.UserMedicineConnector;
import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;

import java.util.List;

public class UserMedicineService {

    private final UserMedicineConnector USER_MEDICINE_CONNECTOR;

    public UserMedicineService(String googleUserId) {

        this.USER_MEDICINE_CONNECTOR = new UserMedicineConnector(googleUserId);
    }

    public boolean insertMedicine(String name, String abbreviation, String type) {

        MedicineConnector medicineConnector = new MedicineConnector(abbreviation, name, type);
        Integer medicineId = medicineConnector.getMedicineIdIfExists();

        if (medicineId == null) {

            return false;
        }

        if (medicineId == 0) {

            medicineId = medicineConnector.insertMedicine();
        }

        USER_MEDICINE_CONNECTOR.updateUserMedicines(medicineId);

        return true;
    }

    public void deleteMedicine(String name, String abbreviation) {

        MedicineConnector medicineConnector = new MedicineConnector(abbreviation, name);
        Integer medicineId = medicineConnector.getMedicineIdByAbbreviation();

        if (medicineId != null && medicineId > 0) {

            USER_MEDICINE_CONNECTOR.deleteUserMedicine(medicineId);
            boolean existsMedicineIdInUserMedicines = USER_MEDICINE_CONNECTOR.existsMedicineIdInUserMedicines(medicineId);

            if (!existsMedicineIdInUserMedicines) {

                medicineConnector.deleteMedicine(medicineId);
            }
        }
    }

    public List<MedicineVo> collectMedicine() {

        return USER_MEDICINE_CONNECTOR.collectUserMedicines();
    }
}
