package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.capi.AreaChart;
import com.unrealpizza.migrainetrackerv3.model.capi.FetchType;
import com.unrealpizza.migrainetrackerv3.model.capi.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.*;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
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
    public AreaChart getAreaChart(
            @RequestParam String accessToken,
            @RequestParam FetchType type,
            @RequestParam String end,
            @RequestParam Integer timeFrameCount,
            @RequestParam TimeFrameUnit timeFrameUnit,
            @RequestParam(required = false) String filter) {

        List<EventVo> events = googleCalendarService.collectEvents(accessToken);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, URLDecoder.decode(filter, StandardCharsets.UTF_8));

        List<EventVo> base = eventFilter.filterMigraineEvents();
        return areaChartService.generateAreaChart(base, type, end, timeFrameCount, timeFrameUnit);
    }
}
