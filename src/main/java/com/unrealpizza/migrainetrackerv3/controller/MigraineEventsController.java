package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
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
            @RequestParam(required = false) String filter) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SessionService.SessionData session = sessionService.get(sessionId);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = session.userId();
        String accessToken = session.accessToken();
        UserContext userContext = new UserContext(userId, accessToken);
        List<EventVo> events = googleCalendarService.collectEvents(userContext);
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
            @RequestParam String date,
            @CookieValue(value = "MT_session", required = false) String sessionId) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SessionService.SessionData session = sessionService.get(sessionId);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = session.userId();
        String accessToken = session.accessToken();
        UserContext userContext = new UserContext(userId, accessToken);
        List<EventVo> events = googleCalendarService.collectEvents(userContext);
        String filter = String.format("{startDate:\"%s\",endDate:\"%s\"}", date, date);
        EventFilter eventFilter = new EventFilter(events, filter);
        List<EventVo> foundEvents = eventFilter.filterMigraineEvents();

        if(!foundEvents.isEmpty()) {
            String eventId = foundEvents.get(0).getId();
            googleCalendarService.removeEvent(userContext, eventId);
        }

        EventVo createdEvent = googleCalendarService.insertEvent(userContext, migraineEventRequest, date);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(createdEvent);
    }
}
