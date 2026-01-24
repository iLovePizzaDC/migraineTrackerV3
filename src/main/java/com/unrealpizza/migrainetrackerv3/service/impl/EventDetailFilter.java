package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.*;
import com.google.gson.reflect.TypeToken;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class EventDetailFilter {
    private final EventVo event;
    private final List<EventVo> filteredEvents;
    private final String filter;

    public EventDetailFilter(EventVo event, List<EventVo> filteredEvents, String filter) {
        this.event = event;
        this.filteredEvents = filteredEvents;
        this.filter = filter;
    }

    public void filterMigraineDetails() {
        Gson gson = new Gson();
        Type mapType = new TypeToken<Map<String, String>>(){}.getType();
        Map<String, String> filters = gson.fromJson(filter, mapType);

        String startDateFilter = filters.get("startDate");
        String endDateFilter = filters.get("endDate");
        String durationFilter = filters.get("duration");
        String intensityFilter = filters.get("intensity");
        String symptomsFilter = filters.get("symptoms");
        String medicinesFilter = filters.get("medicines");
        String midasFilter = filters.get("midas");

        if(applyFilters(startDateFilter, endDateFilter, durationFilter, intensityFilter, symptomsFilter, medicinesFilter, midasFilter)) {
            filteredEvents.add(event);
        }
    }

    private boolean applyFilters(String startDateFilter, String endDateFilter, String durationFilter, String intensityFilter, String symptomsFilter, String medicinesFilter, String midasFilter) {
        return ((startDateFilter == null && endDateFilter == null) || filterDate(startDateFilter, endDateFilter)) &&
                (durationFilter == null || filterDuration(durationFilter)) &&
                (intensityFilter == null || filterIntensity(intensityFilter)) &&
                (symptomsFilter == null || filterSymptoms(symptomsFilter)) &&
                (medicinesFilter == null || filterMedicines(medicinesFilter)) &&
                (midasFilter == null || filterMidasCriteria(midasFilter));
    }

    private boolean filterDate(String startDate, String endDate) {
        String eventDateString = event.getStart().getDate();
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");

        try {
            LocalDate eventDate = LocalDate.parse(eventDateString, formatter);
            LocalDate start = LocalDate.parse(startDate, formatter);
            LocalDate end = LocalDate.parse(endDate, formatter);

            return (eventDate.isEqual(start) || eventDate.isAfter(start)) &&
                    (eventDate.isEqual(end) || eventDate.isBefore(end));
        } catch (DateTimeParseException e) {
            e.printStackTrace();
            return false;
        }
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

    private static boolean isNumeric(String str) {
        try {
            Integer.parseInt(str);

            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }
}