package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
public class MigraineAmountController {
    private final GoogleCalendarService googleCalendarService;

    public MigraineAmountController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("MigraineAmount")
    public int getMigraineAmount(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {

        List<EventVo> events = googleCalendarService.collectEvents(accessToken);
        EventFilter eventFilter;

        eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, filter);

        List<EventVo> filteredEvents = eventFilter.filterMigraineEvents();

        return filteredEvents.size();
    }
}
