package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.util.ArrayList;
import java.util.List;

public class EventFilter {
    private final List<EventVo> events;
    private String filter = null;

    public EventFilter(List<EventVo> events) {
        this.events = events;
    }

    public EventFilter(List<EventVo> events, String filter) {
        this.events = events;
        this.filter = filter;
    }

    public List<EventVo> filterMigraineEvents() {
        List<EventVo> filteredEvents = new ArrayList<>();

        if(events != null){
            for (EventVo event : events) {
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
