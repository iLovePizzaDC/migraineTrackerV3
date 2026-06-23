package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DurationCountService {
    private final List<Event> events;

    public DurationCountService(List<Event> events) {
        this.events = events;
    }

    public double countDuration() {
        BigDecimal duration = BigDecimal.ZERO;

        for (Event event : events) {
            double currentDurationString = EventDetailCollector.collectDurationOfEvent(event.getDescription());
            BigDecimal currentDuration = BigDecimal.valueOf(currentDurationString);
            duration = duration.add(currentDuration);
        }

        return duration.doubleValue();
    }
}
