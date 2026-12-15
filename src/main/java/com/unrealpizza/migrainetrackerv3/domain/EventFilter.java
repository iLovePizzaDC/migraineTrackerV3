package com.unrealpizza.migrainetrackerv3.domain;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;

import java.util.ArrayList;
import java.util.List;

public class EventFilter {

    private final List<EventDto> events;
    private final String filter;

    public EventFilter(List<EventDto> events) {
        this(events, null);
    }

    public EventFilter(List<EventDto> events, String filter) {
        this.events = events;
        this.filter = filter;
    }

    public List<EventDto> filterMigraineEvents() {
        List<EventDto> matches = new ArrayList<>();
        if (events == null) {
            return matches;
        }

        for (EventDto event : events) {
            if (event.getSummary() == null || !event.getSummary().contains("Migraine")) {
                continue;
            }
            if (filter == null || new EventDetailFilter(event, filter).matches()) {
                matches.add(event);
            }
        }

        return matches;
    }

    public List<EventDto> filterProphylaxisEvents() {
        List<EventDto> matches = new ArrayList<>();
        if (events == null) {
            return matches;
        }

        for (EventDto event : events) {
            if (event.getSummary() != null && event.getSummary().equals("Prophylaxis")) {
                matches.add(event);
            }
        }

        return matches;
    }
}
