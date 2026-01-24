package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DurationCountService {
    private final List<EventVo> events;

    public DurationCountService(List<EventVo> events) {
        this.events = events;
    }

    public double countDuration() {
        BigDecimal duration = BigDecimal.ZERO;

        for (EventVo event : events) {
            double currentDurationString = EventDetailCollector.collectDurationOfEvent(event.getDescription());
            BigDecimal currentDuration = BigDecimal.valueOf(currentDurationString);
            duration = duration.add(currentDuration);
        }

        return duration.doubleValue();
    }
}
