package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

@RestController
@RequestMapping("/api")
public class MigraineAmountController {
    private final GoogleCalendarService googleCalendarService;

    public MigraineAmountController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("MigraineAmount")
    public ResponseEntity<Integer> getMigraineAmount(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = dateMin.atStartOfDay(zone).toInstant();
        Instant timeMax = dateMax.plusDays(1).atStartOfDay(zone).toInstant();

        int count = googleCalendarService.countMigraineEvents(userId, timeMin, timeMax, filter);
        return ResponseEntity.ok(count);
    }
}