package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.service.CalendarEventService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestAttribute;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MigraineEventsController {

    private final CalendarEventService calendarEventService;

    public MigraineEventsController(CalendarEventService calendarEventService) {
        this.calendarEventService = calendarEventService;
    }

    @GetMapping("MigraineEvents")
    public ResponseEntity<List<EventDto>> getMigraineEvents(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        return ResponseEntity.ok(calendarEventService.migraineEvents(userId, dateMin, dateMax, filter));
    }

    @PostMapping("MigraineEvent")
    public ResponseEntity<EventDto> postMigraineEvent(
            @RequestBody MigraineEventRequestDto migraineEventRequest,
            @RequestParam LocalDate date,
            @RequestAttribute("userId") Integer userId) {

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(calendarEventService.saveMigraineEvent(userId, date, migraineEventRequest));
    }

    @DeleteMapping("MigraineEvent")
    public ResponseEntity<Object> deleteMigraineEvent(@RequestAttribute("userId") Integer userId,
                                                      @RequestParam LocalDate date) {

        calendarEventService.deleteMigraineEvent(userId, date);

        return ResponseEntity.status(HttpStatus.OK).build();
    }
}
