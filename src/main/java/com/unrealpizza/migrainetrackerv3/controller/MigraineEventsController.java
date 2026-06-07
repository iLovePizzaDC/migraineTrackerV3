package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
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
    private final SessionService sessionService;

    public MigraineEventsController(GoogleCalendarService googleCalendarService, SessionService sessionService) {
        this.googleCalendarService = googleCalendarService;
        this.sessionService = sessionService;
    }

    /**
     * e.g. localhost:8080?accessToken=[TOKEN]&filter={startDate:"2024-03-14",endDate:"2024-05-26",symptoms:"vom"}
     */
    @GetMapping("MigraineEvents")
    public ResponseEntity<?> getMigraineEvents(
            @CookieValue(value = "MT_session", required = false) String sessionId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = sessionService.getUserId(sessionId);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = dateMin.atStartOfDay(zone).toInstant();
        Instant timeMax = dateMax.plusDays(1).atStartOfDay(zone).toInstant();

        List<EventVo> events = googleCalendarService.collectEvents(userId, timeMin, timeMax);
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
    public ResponseEntity<EventVo> postMigraineEvent(
            @RequestBody MigraineEventRequestVo migraineEventRequest,
            @RequestParam LocalDate date,
            @CookieValue(value = "MT_session", required = false) String sessionId) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = sessionService.getUserId(sessionId);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = date.atStartOfDay(zone).toInstant();
        Instant timeMax = date.plusDays(1).atStartOfDay(zone).toInstant();

        List<EventVo> foundEvents = googleCalendarService.collectEvents(userId, timeMin, timeMax);

        if (!foundEvents.isEmpty()) {
            foundEvents.stream()
                    .filter(e -> !"birthday".equals(e.getEventType()))
                    .findFirst()
                    .ifPresent(e -> googleCalendarService.removeEvent(userId, e.getId()));
        }

        EventVo createdEvent = googleCalendarService.insertEvent(userId, migraineEventRequest, date.toString());

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdEvent);
    }
}
