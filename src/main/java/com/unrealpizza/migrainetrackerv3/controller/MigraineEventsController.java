package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilterService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
public class MigraineEventsController {
    // TODO init controller -> returns all migraine events

    /**
     * e.g. localhost:8080?accessToken=[TOKEN]&filter={startDate:"2024-03-14",endDate:"2024-05-26",symptoms:"vom"}
     */
    @CrossOrigin(origins = "http://localhost:3000")
    @GetMapping("MigraineEvents")
    public List<EventVo> getMigraineEvents(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);
        EventFilterService eventFilterService;

        eventFilterService = (filter == null)
                ? new EventFilterService(events)
                : new EventFilterService(events, filter);

        return eventFilterService.filterMigraineEvents();
    }

    @CrossOrigin(origins = "http://localhost:3000")
    @PostMapping("MigraineEvent")
    public void postMigraineEvent(@RequestBody MigraineEventRequestVo migraineEventRequest) {

        System.out.println("Token: " + migraineEventRequest.getToken());
        System.out.println("Start Date: " + migraineEventRequest.getStartDate());
        System.out.println("End Date: " + migraineEventRequest.getEndDate());
        System.out.println("Duration: " + migraineEventRequest.getDuration());
        System.out.println("Intensity: " + migraineEventRequest.getIntensity());
        System.out.println("Symptoms: " + migraineEventRequest.getSymptoms());
        System.out.println("Medicine: " + migraineEventRequest.getMedicine());
        System.out.println("Effectiveness: " + migraineEventRequest.getEffectiveness());
        System.out.println("Access Token: " + migraineEventRequest.getAccessToken());
    }
}
