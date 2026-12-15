package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.AreaChartDto;
import com.unrealpizza.migrainetrackerv3.enums.FetchType;
import com.unrealpizza.migrainetrackerv3.enums.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.service.CalendarEventService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
public class AreaChartController {

    private final CalendarEventService calendarEventService;

    public AreaChartController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping("AreaChart")
    public ResponseEntity<AreaChartDto> getAreaChart(
            @RequestAttribute("userId") Integer userId,
            @RequestParam FetchType type,
            @RequestParam LocalDate end,
            @RequestParam Integer timeFrameCount,
            @RequestParam TimeFrameUnit timeFrameUnit,
            @RequestParam(required = false) String filter) {

        return ResponseEntity.ok(calendarEventService.areaChart(
                userId,
                type,
                end,
                timeFrameCount,
                timeFrameUnit,
                filter
        ));
    }
}
