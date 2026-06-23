package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Event;

import java.util.ArrayList;
import java.util.List;

public class EventFilter {
    private final List<Event> events;
    private String filter = null;

    public EventFilter(List<Event> events) {
        this.events = events;
    }

    public EventFilter(List<Event> events, String filter) {
        this.events = events;
        this.filter = filter;
    }

    public List<Event> filterMigraineEvents() {
        List<Event> filteredEvents = new ArrayList<>();

        if(events != null){
            for (Event event : events) {
                if (event.getSummary() != null && event.getSummary().contains("Migraine")) {
                    if(filter == null) {
                        filteredEvents.add(event);
                    }else{
                        EventDetailFilter eventDetailFilter = new EventDetailFilter(event, filteredEvents, filter);
                        eventDetailFilter.filterMigraineDetails();
                    }
                }
            }
        }

        return filteredEvents;
    }
}
