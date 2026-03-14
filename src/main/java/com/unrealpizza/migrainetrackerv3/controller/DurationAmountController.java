package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import com.unrealpizza.migrainetrackerv3.service.impl.DurationCountService;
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
import java.time.ZoneOffset;
import java.util.List;

@RestController
@RequestMapping("/api")
public class DurationAmountController {
    private final GoogleCalendarService googleCalendarService;
    private final SessionService sessionService;

    public DurationAmountController(GoogleCalendarService googleCalendarService, SessionService sessionService) {
        this.googleCalendarService = googleCalendarService;
        this.sessionService = sessionService;
    }

    @GetMapping("DurationAmount")
    public ResponseEntity<?> getDurationAmount(
            @CookieValue(value = "MT_session", required = false) String sessionId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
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

        Instant timeMin = dateMin.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant timeMax = dateMax.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        List<EventVo> events = googleCalendarService.collectEvents(userContext, timeMin, timeMax);
        EventFilter eventFilter;

        if (filter == null) {
            eventFilter = new EventFilter(events);
        } else {
            String decodedFilter = URLDecoder.decode(filter, StandardCharsets.UTF_8);
            eventFilter = new EventFilter(events, decodedFilter);
        }

        List<EventVo> filteredEvents = eventFilter.filterMigraineEvents();
        DurationCountService durationCountService = new DurationCountService(filteredEvents);

        return ResponseEntity.ok(durationCountService.countDuration());
    }
}
