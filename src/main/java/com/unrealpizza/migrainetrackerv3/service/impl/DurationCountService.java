package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.util.List;

public class DurationCountService {

    private final List<EventVo> events;

    public DurationCountService(List<EventVo> events) {

        this.events = events;
    }

    public int countDuration() {

        int duration = 0;

        for (EventVo event : events) {

            int currentDurationString = EventDetailCollector.collectDurationOfEvent(event.getDescription());
            duration += currentDurationString;
        }

        return duration;
    }
}
