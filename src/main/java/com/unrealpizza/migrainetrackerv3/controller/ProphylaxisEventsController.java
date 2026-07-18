package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.service.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class ProphylaxisEventsController {

    private final GoogleCalendarService googleCalendarService;

    public ProphylaxisEventsController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("ProphylaxisEvents")
    public ResponseEntity<?> getProphylaxisEvents(
            @RequestAttribute("userId") Integer userId) {

        List<EventDto> events = googleCalendarService.collectRecurringEvents(userId);
        EventFilter eventFilter = new EventFilter(events);

        return ResponseEntity.ok(eventFilter.filterProphylaxisEvents());
    }
}
