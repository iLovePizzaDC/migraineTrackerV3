package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DurationCountService {
    private final List<EventDto> events;

    public DurationCountService(List<EventDto> events) {
        this.events = events;
    }

    public double countDuration() {
        BigDecimal duration = BigDecimal.ZERO;

        for (EventDto event : events) {
            double currentDurationString = EventDetailCollector.collectDurationOfEvent(event.getDescription());
            BigDecimal currentDuration = BigDecimal.valueOf(currentDurationString);
            duration = duration.add(currentDuration);
        }

        return duration.doubleValue();
    }
}
