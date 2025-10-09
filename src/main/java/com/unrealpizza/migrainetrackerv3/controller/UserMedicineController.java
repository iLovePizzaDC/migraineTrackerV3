package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.MedicineVo;
import com.unrealpizza.migrainetrackerv3.service.impl.UserMedicineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserMedicineController {
    private final UserMedicineService userMedicineService;

    public static class UserMedicineRequest {
        public String googleUserId;
    }

    public UserMedicineController(UserMedicineService userMedicineService) {
        this.userMedicineService = userMedicineService;
    }

    @GetMapping("UserMedicine")
    public List<MedicineVo> getUserMedicine(@RequestParam String googleUserId) {
        return userMedicineService.collectMedicine(googleUserId);
    }

    @PostMapping("UserMedicine")
    public ResponseEntity<String> postUserMedicine(@RequestBody UserMedicineRequest request,
                                                   @RequestParam String name,
                                                   @RequestParam String abbreviation,
                                                   @RequestParam String type) {
        boolean isMedicineInserted = userMedicineService.insertMedicine(name, abbreviation, type, request.googleUserId);

        if(isMedicineInserted) {

            return ResponseEntity.status(HttpStatus.CREATED).body("Medicine inserted successfully");
        } else {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Medicine with abbreviation already exists");
        }
    }

    @DeleteMapping("UserMedicine")
    public void deleteUserMedicine(@RequestBody UserMedicineRequest request,
                                   @RequestParam String abbreviation){
        userMedicineService.deleteMedicine(abbreviation, request.googleUserId);
    }
}
