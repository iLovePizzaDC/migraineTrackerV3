package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MigraineEventsController {
    // TODO init controller -> returns all migraine events evtl with date range?
    @GetMapping("MigraineEvents")
    public String getMigraineEvents(@RequestParam(value = "accessToken") String accessToken) {

        return GoogleCalendarService.collectEvents(accessToken);
    }
}
