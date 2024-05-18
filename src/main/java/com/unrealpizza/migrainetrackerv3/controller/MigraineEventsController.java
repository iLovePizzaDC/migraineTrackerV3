package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilterService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class MigraineEventsController {
    // TODO init controller -> returns all migraine events evtl with date range?
    @GetMapping("MigraineEvents")
    public List<EventVo> getMigraineEvents(@RequestParam(value = "accessToken") String accessToken) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);
        EventFilterService eventFilterService = new EventFilterService(events);
        List<EventVo> filteredEvents = eventFilterService.filterMigraineEvents();

        return filteredEvents;
    }
}
