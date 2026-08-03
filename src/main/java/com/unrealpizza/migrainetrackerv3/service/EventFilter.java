package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;

import java.util.ArrayList;
import java.util.List;

public class EventFilter {

    private final List<EventDto> events;
    private String filter = null;

    public EventFilter(List<EventDto> events) {
        this.events = events;
    }

    public EventFilter(List<EventDto> events, String filter) {
        this.events = events;
        this.filter = filter;
    }

    public List<EventDto> filterMigraineEvents() {
        List<EventDto> filteredEvents = new ArrayList<>();

        if (events != null) {
            for (EventDto event : events) {
                if (event.getSummary() != null && event.getSummary().contains("Migraine")) {
                    if (filter == null) {
                        filteredEvents.add(event);
                    } else {
                        EventDetailFilter eventDetailFilter = new EventDetailFilter(event, filteredEvents, filter);
                        eventDetailFilter.filterMigraineDetails();
                    }
                }
            }
        }

        return filteredEvents;
    }

    public List<EventDto> filterProphylaxisEvents() {
        List<EventDto> filteredEvents = new ArrayList<>();

        if (events != null) {
            for (EventDto event : events) {
                if (event.getSummary() != null && event.getSummary().equals("Prophylaxis")) {
                    filteredEvents.add(event);
                }
            }
        }

        return filteredEvents;
    }
}
