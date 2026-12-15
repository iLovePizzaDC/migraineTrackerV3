package com.unrealpizza.migrainetrackerv3.domain;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;

import java.math.BigDecimal;
import java.util.List;

public class DurationCounter {

    private final List<EventDto> events;

    public DurationCounter(List<EventDto> events) {
        this.events = events;
    }

    public double countDuration() {
        BigDecimal duration = BigDecimal.ZERO;

        for (EventDto event : events) {
            double currentDurationString = EventDetails.collectDurationOfEvent(event.getDescription());
            BigDecimal currentDuration = BigDecimal.valueOf(currentDurationString);
            duration = duration.add(currentDuration);
        }

        return duration.doubleValue();
    }
}
