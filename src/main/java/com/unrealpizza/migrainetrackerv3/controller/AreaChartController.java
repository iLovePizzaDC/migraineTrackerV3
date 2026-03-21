package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.capi.FetchType;
import com.unrealpizza.migrainetrackerv3.model.capi.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import com.unrealpizza.migrainetrackerv3.service.impl.*;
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
public class AreaChartController {
    private final GoogleCalendarService googleCalendarService;
    private final AreaChartService areaChartService;
    private final SessionService sessionService;

    public AreaChartController(GoogleCalendarService googleCalendarService, AreaChartService areaChartService, SessionService sessionService) {
        this.googleCalendarService = googleCalendarService;
        this.areaChartService = areaChartService;
        this.sessionService = sessionService;
    }

    @GetMapping("AreaChart")
    public ResponseEntity<?> getAreaChart(
            @CookieValue(value = "MT_session", required = false) String sessionId,
            @RequestParam FetchType type,
            @RequestParam LocalDate end,
            @RequestParam Integer timeFrameCount,
            @RequestParam TimeFrameUnit timeFrameUnit,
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

        LocalDate dateMin = switch (timeFrameUnit) {
            case DAYS ->
                    end.minusDays(timeFrameCount);

            case MONTHS ->
                    end.minusMonths(timeFrameCount)
                            .withDayOfMonth(1);
        };

        Instant timeMin = dateMin
                .atStartOfDay(ZoneOffset.UTC)
                .toInstant();

        Instant timeMax = switch (timeFrameUnit) {
            case DAYS ->
                    end.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

            case MONTHS ->
                    end.plusMonths(1).withDayOfMonth(1)
                            .atStartOfDay(ZoneOffset.UTC)
                            .toInstant();
        };

        List<EventVo> events = googleCalendarService.collectEvents(userContext, timeMin, timeMax);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, URLDecoder.decode(filter, StandardCharsets.UTF_8));

        List<EventVo> base = eventFilter.filterMigraineEvents();
        return ResponseEntity.ok(areaChartService.generateAreaChart(base, type, filter, end, timeFrameCount, timeFrameUnit));
    }
}
