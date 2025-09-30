package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.MedicineConnector;
import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import org.springframework.stereotype.Service;

@Service
public class MedicineService {
    private final MedicineConnector medicineConnector;

    public MedicineService(MedicineConnector medicineConnector) {
        this.medicineConnector = medicineConnector;
    }

    public MedicineVo getMedicineByAbbreviation(String abbreviation) {
        return medicineConnector.getMedicine(abbreviation);
    }
}
