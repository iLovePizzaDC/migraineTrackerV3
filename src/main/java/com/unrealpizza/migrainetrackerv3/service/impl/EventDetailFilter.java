package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class EventDetailFilter {
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final EventDto event;
    private final List<EventDto> filteredEvents;
    private final String filter;

    public EventDetailFilter(EventDto event, List<EventDto> filteredEvents, String filter) {
        this.event = event;
        this.filteredEvents = filteredEvents;
        this.filter = filter;
    }

    private static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    public void filterMigraineDetails() {
        Map<String, String> filters;
        try {
            filters = JSON_MAPPER.readValue(filter, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid filter JSON: " + filter, e);
        }

        String durationFilter = filters.get("duration");
        String intensityFilter = filters.get("intensity");
        String symptomsFilter = filters.get("symptoms");
        String medicinesFilter = filters.get("medicines");
        String midasFilter = filters.get("midas");

        if (applyFilters(durationFilter, intensityFilter, symptomsFilter, medicinesFilter, midasFilter)) {
            filteredEvents.add(event);
        }
    }

    private boolean applyFilters(String durationFilter, String intensityFilter, String symptomsFilter, String medicinesFilter, String midasFilter) {
        return ((durationFilter == null || filterDuration(durationFilter)) &&
                (intensityFilter == null || filterIntensity(intensityFilter)) &&
                (symptomsFilter == null || filterSymptoms(symptomsFilter)) &&
                (medicinesFilter == null || filterMedicines(medicinesFilter)) &&
                (midasFilter == null || filterMidasCriteria(midasFilter)));
    }

    private boolean filterDuration(String filter) {
        String eventDescription = event.getDescription();
        double duration = EventDetailCollector.collectDurationOfEvent(eventDescription);

        return (isNumeric(filter) && duration <= Integer.parseInt(filter));
    }

    private boolean filterIntensity(String filter) {
        String eventDescription = event.getDescription();
        String intensity = EventDetailCollector.collectIntensityOfEvent(eventDescription);

        return filter.equalsIgnoreCase(intensity);
    }

    private boolean filterSymptoms(String filter) {
        String eventDescription = event.getDescription();
        List<String> symptoms = EventDetailCollector.collectSymptomsOfEvent(eventDescription);
        List<String> filterSymptoms = Arrays.asList(filter.split(","));

        return symptoms.stream().anyMatch(filterSymptoms::contains);
    }

    private boolean filterMedicines(String filter) {
        String eventDescription = event.getDescription();
        List<String> medicines = EventDetailCollector.collectMedicinesOfEvent(eventDescription);
        List<String> filterMedicines = Arrays.asList(filter.split(","));

        return medicines.stream().anyMatch(filterMedicines::contains);
    }

    private boolean filterMidasCriteria(String filter) {
        String eventDescription = event.getDescription();
        List<String> midasCriteria = EventDetailCollector.collectMidasCriteriaOfEvent(eventDescription);
        List<String> filterMidasCriteria = Arrays.asList(filter.split(","));

        return midasCriteria.stream().anyMatch(filterMidasCriteria::contains);
    }
}