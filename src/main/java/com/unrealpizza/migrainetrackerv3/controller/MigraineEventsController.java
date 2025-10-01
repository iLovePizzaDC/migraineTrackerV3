package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MigraineEventsController {
    private final GoogleCalendarService googleCalendarService;

    public MigraineEventsController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    /**
     * e.g. localhost:8080?accessToken=[TOKEN]&filter={startDate:"2024-03-14",endDate:"2024-05-26",symptoms:"vom"}
     */
    @GetMapping("MigraineEvents")
    public List<EventVo> getMigraineEvents(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {
        List<EventVo> events = googleCalendarService.collectEvents(accessToken);
        EventFilter eventFilter;

        if (filter == null) {
            eventFilter = new EventFilter(events);
        } else {
            String decodedFilter = URLDecoder.decode(filter, StandardCharsets.UTF_8);
            eventFilter = new EventFilter(events, decodedFilter);
        }

        return eventFilter.filterMigraineEvents();
    }

    @PostMapping("MigraineEvent")
    public ResponseEntity<EventVo> postMigraineEvent(
            @RequestBody MigraineEventRequestVo migraineEventRequest,
            @RequestParam String date,
            @RequestParam String accessToken) {
        List<EventVo> events = googleCalendarService.collectEvents(accessToken);
        String filter = String.format("{startDate:\"%s\",endDate:\"%s\"}", date, date);
        EventFilter eventFilter = new EventFilter(events, filter);
        List<EventVo> foundEvents = eventFilter.filterMigraineEvents();

        if(!foundEvents.isEmpty()) {
            String eventId = foundEvents.get(0).getId();
            googleCalendarService.removeEvent(eventId, accessToken);
        }

        EventVo createdEvent = googleCalendarService.insertEvent(migraineEventRequest, date, accessToken);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdEvent);
    }
}
