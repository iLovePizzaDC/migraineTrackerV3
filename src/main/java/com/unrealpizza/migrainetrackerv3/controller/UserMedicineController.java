package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import com.unrealpizza.migrainetrackerv3.service.impl.UserMedicineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class UserMedicineController {

    @GetMapping("UserMedicine")
    public List<MedicineVo> getUserMedicine(@RequestParam String googleUserId) {

        UserMedicineService userMedicineService = new UserMedicineService(googleUserId);

        return userMedicineService.collectMedicine();
    }

    @PostMapping("UserMedicine")
    public ResponseEntity<String> postUserMedicine(@RequestBody String googleUserId,
                                                   @RequestParam String name,
                                                   @RequestParam String abbreviation,
                                                   @RequestParam String type) {

        UserMedicineService userMedicineService = new UserMedicineService(googleUserId);
        boolean isMedicineInserted = userMedicineService.insertMedicine(name, abbreviation, type);

        if(isMedicineInserted) {

            return ResponseEntity.status(HttpStatus.CREATED).body("Medicine inserted successfully");
        } else {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Medicine with abbreviation already exists");
        }
    }

    @DeleteMapping("UserMedicine")
    public void deleteUserMedicine(@RequestBody String googleUserId,
                                   @RequestParam String name,
                                   @RequestParam String abbreviation){

        UserMedicineService userMedicineService = new UserMedicineService(googleUserId);
        userMedicineService.deleteMedicine(name, abbreviation);
    }
}
