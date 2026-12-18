package com.unrealpizza.migrainetrackerv3.domain;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.List;
import java.util.Map;

public class EventDetailFilter {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final EventDto event;
    private final String filter;

    public EventDetailFilter(EventDto event, String filter) {
        this.event = event;
        this.filter = filter;
    }

    public boolean matches() {
        Map<String, String> filters;
        try {
            filters = JSON_MAPPER.readValue(filter, new TypeReference<>() {
            });
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid filter JSON: " + filter, e);
        }

        return matches(
                filters.get("duration"),
                filters.get("intensity"),
                filters.get("symptoms"),
                filters.get("medicines"),
                filters.get("midas")
        );
    }

    private boolean matches(
            String durationFilter,
            String intensityFilter,
            String symptomsFilter,
            String medicinesFilter,
            String midasFilter) {
        return (durationFilter == null || durationAtMost(durationFilter))
                && (intensityFilter == null || intensityEquals(intensityFilter))
                && (symptomsFilter == null || hasSymptom(symptomsFilter))
                && (medicinesFilter == null || hasMedicine(medicinesFilter))
                && (midasFilter == null || hasMidasCriterion(midasFilter));
    }

    private boolean durationAtMost(String filter) {
        if (!isNumeric(filter)) {
            return false;
        }

        double duration = EventDetails.collectDurationOfEvent(event.getDescription());
        return duration <= Integer.parseInt(filter);
    }

    private boolean intensityEquals(String filter) {
        String intensity = EventDetails.collectIntensityOfEvent(event.getDescription());
        return filter.equalsIgnoreCase(intensity);
    }

    private boolean hasSymptom(String filter) {
        List<String> symptoms = EventDetails.collectSymptomsOfEvent(event.getDescription());
        return symptoms.stream().anyMatch(tokens(filter)::contains);
    }

    private boolean hasMedicine(String filter) {
        List<String> medicines = EventDetails.collectMedicinesOfEvent(event.getDescription());
        return medicines.stream().anyMatch(tokens(filter)::contains);
    }

    private boolean hasMidasCriterion(String filter) {
        List<String> criteria = EventDetails.collectMidasCriteriaOfEvent(event.getDescription());
        return criteria.stream().anyMatch(tokens(filter)::contains);
    }

    private static List<String> tokens(String filter) {
        return Arrays.stream(filter.split(","))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .toList();
    }

    private static boolean isNumeric(String value) {
        try {
            Integer.parseInt(value);
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}
