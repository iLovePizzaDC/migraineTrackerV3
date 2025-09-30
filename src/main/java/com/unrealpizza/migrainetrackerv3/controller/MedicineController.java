package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import com.unrealpizza.migrainetrackerv3.service.impl.MedicineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class MedicineController {
    private final MedicineService medicineService;

    public MedicineController(MedicineService medicineService) {
        this.medicineService = medicineService;
    }

    @GetMapping("Medicine")
    public MedicineVo getMedicine(@RequestParam String medicineAbbreviation) {
        return medicineService.getMedicineByAbbreviation(medicineAbbreviation);
    }
}
