package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

@RestController
@RequestMapping("/api")
public class MigraineAmountController {
    private final GoogleCalendarService googleCalendarService;
    private final SessionService sessionService;

    public MigraineAmountController(GoogleCalendarService googleCalendarService, SessionService sessionService) {
        this.googleCalendarService = googleCalendarService;
        this.sessionService = sessionService;
    }

    @GetMapping("MigraineAmount")
    public ResponseEntity<Integer> getMigraineAmount(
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

        UserContext userContext = new UserContext(session.userId(), session.accessToken());

        Instant timeMin = dateMin.atStartOfDay(ZoneOffset.UTC).toInstant();
        Instant timeMax = dateMax.plusDays(1)
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        int count = googleCalendarService.countMigraineEvents(userContext, timeMin, timeMax, filter);
        return ResponseEntity.ok(count);
    }
}
