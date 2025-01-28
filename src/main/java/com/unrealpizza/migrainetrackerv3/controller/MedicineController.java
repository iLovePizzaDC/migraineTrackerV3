package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import com.unrealpizza.migrainetrackerv3.service.impl.MedicineService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MedicineController {

    @GetMapping("Medicine")
    public MedicineVo getMedicine(@RequestParam String medicineAbbreviation) {

        MedicineService medicineService = new MedicineService(medicineAbbreviation);

        return medicineService.getMedicineByAbbreviation();
    }
}
