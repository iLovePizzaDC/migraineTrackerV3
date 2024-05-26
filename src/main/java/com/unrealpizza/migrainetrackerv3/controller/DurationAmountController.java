package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilterService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

public class DurationAmountController {

    // TODO params: migraine events as json + filter -> returns text
    @GetMapping("DurationAmount")
    public int getMigraineEvents(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);
        EventFilterService eventFilterService;

        eventFilterService = (filter == null)
                ? new EventFilterService(events)
                : new EventFilterService(events, filter);

        List<EventVo> filteredEvents = eventFilterService.filterMigraineEvents();
        // TODO count duration of filteredEvents

        return filteredEvents.size();
    }
}
