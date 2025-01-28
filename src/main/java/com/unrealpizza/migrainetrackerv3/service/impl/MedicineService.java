package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.MedicineConnector;
import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;

public class MedicineService {

    private final MedicineConnector MEDICINE_CONNECTOR;

    public MedicineService(String abbreviation) {

        MEDICINE_CONNECTOR = new MedicineConnector(abbreviation);
    }

    public MedicineVo getMedicineByAbbreviation() {

        return MEDICINE_CONNECTOR.getMedicine();
    }
}
