package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import com.unrealpizza.migrainetrackerv3.service.impl.UserMedicineService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class UserMedicineController {
    private final UserMedicineService userMedicineService;

    public UserMedicineController(UserMedicineService userMedicineService) {
        this.userMedicineService = userMedicineService;
    }

    @GetMapping("UserMedicine")
    public ResponseEntity<List<MedicineDto>> getUserMedicine(@RequestAttribute("userId") Integer userId) {
        return ResponseEntity.ok(userMedicineService.collectMedicine(userId));
    }

    @PostMapping("UserMedicine")
    public ResponseEntity<String> postUserMedicine(@RequestAttribute("userId") Integer userId,
                                                   @RequestParam String name,
                                                   @RequestParam String abbreviation,
                                                   @RequestParam String type) {

        boolean isMedicineInserted = userMedicineService.insertMedicine(name, abbreviation, type, userId);

        if(isMedicineInserted) {

            return ResponseEntity.status(HttpStatus.CREATED).body("Medicine inserted successfully");
        } else {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Medicine with abbreviation already exists");
        }
    }

    @DeleteMapping("UserMedicine")
    public ResponseEntity<Object> deleteUserMedicine(@RequestAttribute("userId") Integer userId,
                                                     @RequestParam String abbreviation){

        userMedicineService.deleteMedicine(abbreviation, userId);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}