package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.lang.reflect.Type;
import java.util.*;

public class EventDetailFilter {

    private final EventVo event;
    private final List<EventVo> filteredEvents;
    private final String filter;

    public EventDetailFilter(EventVo event, List<EventVo> filteredEvents, String filter) {

        this.event = event;
        this.filteredEvents = filteredEvents;
        this.filter = filter;
    }

    public List<EventVo> filterMigraineDetails() {

        Gson gson = new Gson();
        Type mapType = new TypeToken<Map<String, String>>(){}.getType();
        Map<String, String> filters = gson.fromJson(filter, mapType);

        String durationFilter = filters.get("duration");
        String intensityFilter = filters.get("intensity");
        String symptomsFilter = filters.get("symptoms");

        if(applyFilters(event, durationFilter, intensityFilter, symptomsFilter)) {

            filteredEvents.add(event);
        }

        return filteredEvents;
    }

    private boolean applyFilters(EventVo event, String durationFilter, String intensityFilter, String symptomsFilter) {

        return (durationFilter == null || filterDuration(event, durationFilter)) &&
                (intensityFilter == null || filterIntensity(event, intensityFilter)) &&
                (symptomsFilter == null || filterSymptoms(event, symptomsFilter));
    }

    private boolean filterDuration(EventVo event, String filter) {

        String eventDescription = event.getDescription();
        String duration = EventDetailCollector.collectDurationOfEvent(eventDescription);

        return isNumeric(filter) && Integer.parseInt(duration) <= Integer.parseInt(filter);
    }


    private boolean filterIntensity(EventVo event, String filter) {

        String eventDescription = event.getDescription();
        String intensity = EventDetailCollector.collectIntensityOfEvent(eventDescription);

        return filter.equalsIgnoreCase(intensity);
    }

    private boolean filterSymptoms(EventVo event, String filter) {

        String eventDescription = event.getDescription();
        List<String> symptoms = EventDetailCollector.collectSymptomsOfEvent(eventDescription);
        List<String> filterSymptoms = Arrays.asList(filter.split(","));

        return new HashSet<>(symptoms).containsAll(filterSymptoms);
    }

    private void filterMedicine(EventVo event, List<EventVo> filteredEvents) {

    }

    private void filterEffectiveness(EventVo event, List<EventVo> filteredEvents) {

    }

    private static boolean isNumeric(String str) {

        try {

            Integer.parseInt(str);

            return true;
        } catch (NumberFormatException e) {

            return false;
        }
    }
}
