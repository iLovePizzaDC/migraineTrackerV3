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
public class MidasScoreController {

    private final CalendarEventService calendarEventService;

    public MidasScoreController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping("MidasScore")
    public ResponseEntity<Integer> getMidasScore(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate end) {

        return ResponseEntity.ok(calendarEventService.midasScore(userId, end));
    }
}
