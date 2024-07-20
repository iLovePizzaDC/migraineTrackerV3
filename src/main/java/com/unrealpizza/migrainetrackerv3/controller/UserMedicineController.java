package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.UserMedicineService;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000", "https://migrainetracker.ddns.net"})
public class UserMedicineController {

    @GetMapping("UserMedicine")
    public Map<String, String> getUserMedicine(@RequestParam String googleUserId) {

        UserMedicineService userMedicineService = new UserMedicineService(googleUserId);

        return userMedicineService.collectMedicine();
    }

    @PostMapping("UserMedicine")
    public void postUserMedicine(@RequestBody String googleUserId,
                                 @RequestParam String name,
                                 @RequestParam String abbreviation) {

        UserMedicineService userMedicineService = new UserMedicineService(googleUserId);
        userMedicineService.insertMedicine(name, abbreviation);
    }

    @DeleteMapping("UserMedicine")
    public void deleteUserMedicine(@RequestBody String googleUserId,
                                   @RequestParam String name,
                                   @RequestParam String abbreviation){

        UserMedicineService userMedicineService = new UserMedicineService(googleUserId);
        userMedicineService.deleteMedicine(name, abbreviation);
    }
}
