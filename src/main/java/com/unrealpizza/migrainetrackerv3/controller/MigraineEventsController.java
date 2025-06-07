package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilterService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class MigraineEventsController {

    /**
     * e.g. localhost:8080?accessToken=[TOKEN]&filter={startDate:"2024-03-14",endDate:"2024-05-26",symptoms:"vom"}
     */
    @GetMapping("MigraineEvents")
    public List<EventVo> getMigraineEvents(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);
        EventFilterService eventFilterService;

        eventFilterService = (filter == null)
                ? new EventFilterService(events)
                : new EventFilterService(events, filter);

        return eventFilterService.filterMigraineEvents();
    }

    @PostMapping("MigraineEvent")
    public void postMigraineEvent(
            @RequestBody MigraineEventRequestVo migraineEventRequest,
            @RequestParam String date,
            @RequestParam String accessToken) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);

        String filter = String.format("{startDate:\"%s\",endDate:\"%s\"}", date, date);

        EventFilterService eventFilterService = new EventFilterService(events, filter);
        List<EventVo> foundEvents = eventFilterService.filterMigraineEvents();

        if(!foundEvents.isEmpty()) {

            String eventId = foundEvents.get(0).getId();

            GoogleCalendarService.removeEvent(eventId, accessToken);
        }

        GoogleCalendarService.insertEvent(migraineEventRequest, date, accessToken);
    }
}
