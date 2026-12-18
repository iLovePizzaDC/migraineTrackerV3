package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.MedicineStockDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockQuantityDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineStockRequestDto;
import com.unrealpizza.migrainetrackerv3.service.MedicineStockService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MedicineStockController {

    private final MedicineStockService medicineStockService;

    public MedicineStockController(MedicineStockService medicineStockService) {
        this.medicineStockService = medicineStockService;
    }

    @GetMapping("MedicineStock")
    public ResponseEntity<List<MedicineStockDto>> getMedicineStock(@RequestAttribute("userId") Integer userId) {

        return ResponseEntity.ok(medicineStockService.collect(userId));
    }

    @PostMapping("MedicineStock")
    public ResponseEntity<?> postMedicineStock(@RequestAttribute("userId") Integer userId,
                                               @RequestBody MedicineStockRequestDto request) {

        try {
            MedicineStockDto stock = medicineStockService.create(userId, request);

            return ResponseEntity.status(HttpStatus.CREATED).body(stock);
        } catch (IllegalArgumentException ex) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @PatchMapping("MedicineStock/{id}")
    public ResponseEntity<?> patchMedicineStock(@RequestAttribute("userId") Integer userId,
                                                @PathVariable String id,
                                                @RequestBody MedicineStockQuantityDto request) {

        try {
            MedicineStockDto stock = medicineStockService.updateQuantity(userId, id, request);

            if (stock == null) {

                return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
            }

            return ResponseEntity.ok(stock);
        } catch (IllegalArgumentException ex) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
        }
    }

    @DeleteMapping("MedicineStock/{id}")
    public ResponseEntity<Void> deleteMedicineStock(@RequestAttribute("userId") Integer userId,
                                                    @PathVariable String id) {

        if (!medicineStockService.delete(userId, id)) {

            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.ok().build();
    }
}
