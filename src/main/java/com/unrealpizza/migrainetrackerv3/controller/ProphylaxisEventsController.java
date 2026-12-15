package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.service.CalendarEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProphylaxisEventsController {

    private final CalendarEventService calendarEventService;

    public ProphylaxisEventsController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping("ProphylaxisEvents")
    public ResponseEntity<List<EventDto>> getProphylaxisEvents(@RequestAttribute("userId") Integer userId) {
        return ResponseEntity.ok(calendarEventService.prophylaxisEvents(userId));
    }
}
