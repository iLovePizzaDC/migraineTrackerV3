package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import org.springframework.stereotype.Service;

@Service
public class MedicineService {

    private final MedicineRepository medicineRepository;

    public MedicineService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public MedicineDto getMedicineByAbbreviation(String abbreviation) {
        return medicineRepository.getMedicine(abbreviation);
    }
}
