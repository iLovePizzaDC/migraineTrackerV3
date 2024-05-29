package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilterService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@CrossOrigin(origins = {"http://localhost:8080", "http://localhost:3000", "https://migrainetracker.ddns.net"})
public class MigraineAmountController {

    // TODO params: migraine events as json + filter -> returns text
    @GetMapping("MigraineAmount")
    public int getMigraineAmount(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);
        EventFilterService eventFilterService;

        eventFilterService = (filter == null)
                ? new EventFilterService(events)
                : new EventFilterService(events, filter);

        List<EventVo> filteredEvents = eventFilterService.filterMigraineEvents();

        return filteredEvents.size();
    }
}
