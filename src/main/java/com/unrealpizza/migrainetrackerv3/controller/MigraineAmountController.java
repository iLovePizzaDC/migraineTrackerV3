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
public class MigraineAmountController {

    private final CalendarEventService calendarEventService;

    public MigraineAmountController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping("MigraineAmount")
    public ResponseEntity<Integer> getMigraineAmount(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        return ResponseEntity.ok(calendarEventService.migraineCount(userId, dateMin, dateMax, filter));
    }
}
