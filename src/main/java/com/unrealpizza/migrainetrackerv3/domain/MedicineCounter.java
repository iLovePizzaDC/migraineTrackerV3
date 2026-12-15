package com.unrealpizza.migrainetrackerv3.domain;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.*;
import java.util.stream.Collectors;

public class MedicineCounter {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final List<EventDto> events;
    private final String filter;

    private Set<String> medicineFilterSet = null;
    private Map<String, String> effectivenessFilterMap = null;

    public MedicineCounter(List<EventDto> events) {
        this.events = events;
        this.filter = null;
    }

    public MedicineCounter(List<EventDto> events, String filter) {
        this.events = events;
        this.filter = filter;

        parseFilter();
    }

    public int countMedicine() {
        int medicineCount = 0;

        for (EventDto event : events) {
            List<String> eventMedicines = EventDetails.collectMedicinesOfEvent(event.getDescription());
            List<String> eventEffectiveness = EventDetails.collectEffectivenessOfEvent(event.getDescription());

            for (int index = 0; index < eventMedicines.size(); index++) {
                String medicine = eventMedicines.get(index);
                String effectiveness = eventEffectiveness.get(index);

                boolean matchesMedicineFilter = (medicineFilterSet == null || medicineFilterSet.contains(medicine));
                boolean matchesEffectivenessFilter = (effectivenessFilterMap == null || Objects.equals(effectivenessFilterMap.get(medicine), effectiveness));

                if (matchesMedicineFilter && matchesEffectivenessFilter) {
                    medicineCount++;
                }
            }
        }

        return medicineCount;
    }

    private void parseFilter() {
        if (filter == null || filter.isEmpty()) {
            return;
        }

        try {
            Map<String, Object> filters = JSON_MAPPER.readValue(filter, new TypeReference<>() {
            });

            if (filters.containsKey("effectiveness")) {
                effectivenessFilterMap = JSON_MAPPER.convertValue(
                        filters.get("effectiveness"),
                        new TypeReference<Map<String, String>>() {
                        }
                );
            }

            if (filters.containsKey("medicines")) {
                String medicinesString = filters.get("medicines").toString();
                medicineFilterSet = Arrays.stream(medicinesString.split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty())
                        .collect(Collectors.toSet());
            }
        } catch (Exception e) {
            throw new IllegalArgumentException("Invalid filter JSON: " + filter, e);
        }
    }
}