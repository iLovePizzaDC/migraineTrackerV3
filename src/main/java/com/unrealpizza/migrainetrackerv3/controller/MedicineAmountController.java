package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.CalendarEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class MedicineAmountController {

    private final CalendarEventService calendarEventService;

    public MedicineAmountController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping("MedicineAmount")
    public ResponseEntity<Integer> getMedicineAmount(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        return ResponseEntity.ok(calendarEventService.medicineCount(userId, dateMin, dateMax, filter));
    }
}
