package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.enums.FetchType;
import com.unrealpizza.migrainetrackerv3.enums.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.service.AreaChartService;
import com.unrealpizza.migrainetrackerv3.service.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.GoogleCalendarService;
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
public class AreaChartController {

    private final GoogleCalendarService googleCalendarService;
    private final AreaChartService areaChartService;

    public AreaChartController(GoogleCalendarService googleCalendarService, AreaChartService areaChartService) {
        this.googleCalendarService = googleCalendarService;
        this.areaChartService = areaChartService;
    }

    @GetMapping("AreaChart")
    public ResponseEntity<?> getAreaChart(
            @RequestAttribute("userId") Integer userId,
            @RequestParam FetchType type,
            @RequestParam LocalDate end,
            @RequestParam Integer timeFrameCount,
            @RequestParam TimeFrameUnit timeFrameUnit,
            @RequestParam(required = false) String filter) {

        LocalDate dateMin = switch (timeFrameUnit) {
            case DAYS -> end.minusDays(timeFrameCount);

            case MONTHS -> end.minusMonths(timeFrameCount)
                    .withDayOfMonth(1);
        };

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = dateMin
                .atStartOfDay(zone)
                .toInstant();
        Instant timeMax = switch (timeFrameUnit) {
            case DAYS -> end.plusDays(1).atStartOfDay(zone).toInstant();

            case MONTHS -> end.plusMonths(1).withDayOfMonth(1)
                    .atStartOfDay(zone)
                    .toInstant();
        };

        List<EventDto> events = googleCalendarService.collectEvents(userId, timeMin, timeMax);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, URLDecoder.decode(filter, StandardCharsets.UTF_8));

        List<EventDto> base = eventFilter.filterMigraineEvents();

        return ResponseEntity.ok(areaChartService.generateAreaChart(base, type, filter, end, timeFrameCount, timeFrameUnit));
    }
}