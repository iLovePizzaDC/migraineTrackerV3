package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.capi.AreaChart;
import com.unrealpizza.migrainetrackerv3.model.capi.FetchType;
import com.unrealpizza.migrainetrackerv3.model.capi.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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
            @RequestParam String end,
            @RequestParam Integer timeFrameCount,
            @RequestParam TimeFrameUnit timeFrameUnit,
            @RequestParam(required = false) String filter) {
        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        var tokens = sessionService.get(sessionId);

        if (tokens == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        String accessToken = tokens.accessToken();
        List<EventVo> events = googleCalendarService.collectEvents(accessToken);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, URLDecoder.decode(filter, StandardCharsets.UTF_8));

        List<EventVo> base = eventFilter.filterMigraineEvents();
        return ResponseEntity.ok(areaChartService.generateAreaChart(base, type, end, timeFrameCount, timeFrameUnit));
    }
}
