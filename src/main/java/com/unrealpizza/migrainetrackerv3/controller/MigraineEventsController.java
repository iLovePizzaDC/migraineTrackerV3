package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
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
    public ResponseEntity<?> getMigraineEvents(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = dateMin.atStartOfDay(zone).toInstant();
        Instant timeMax = dateMax.plusDays(1).atStartOfDay(zone).toInstant();

        List<EventDto> events = googleCalendarService.collectEvents(userId, timeMin, timeMax);
        EventFilter eventFilter;

        if (filter == null) {
            eventFilter = new EventFilter(events);
        } else {
            String decodedFilter = URLDecoder.decode(filter, StandardCharsets.UTF_8);
            eventFilter = new EventFilter(events, decodedFilter);
        }

        return ResponseEntity.ok(eventFilter.filterMigraineEvents());
    }

    @PostMapping("MigraineEvent")
    public ResponseEntity<EventDto> postMigraineEvent(
            @RequestBody MigraineEventRequestDto migraineEventRequest,
            @RequestParam LocalDate date,
            @RequestAttribute("userId") Integer userId) {

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = date.atStartOfDay(zone).toInstant();
        Instant timeMax = date.plusDays(1).atStartOfDay(zone).toInstant();

        List<EventDto> foundEvents = googleCalendarService.collectEvents(userId, timeMin, timeMax);

        if (!foundEvents.isEmpty()) {
            foundEvents.stream()
                    .filter(e -> "Migraine".equals(e.getSummary()))
                    .findFirst()
                    .ifPresent(e -> googleCalendarService.removeEvent(userId, e.getId()));
        }

        EventDto createdEvent = googleCalendarService.insertEvent(userId, migraineEventRequest, date.toString());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdEvent);
    }
}