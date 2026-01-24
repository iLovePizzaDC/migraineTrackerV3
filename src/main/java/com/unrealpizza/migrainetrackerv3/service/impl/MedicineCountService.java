package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import org.springframework.stereotype.Service;

import java.lang.reflect.Type;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class MedicineCountService {
    private final List<EventVo> events;
    private final String filter;

    private Set<String> medicineFilterSet = null;
    private Map<String, String> effectivenessFilterMap = null;

    public MedicineCountService(List<EventVo> events) {
        this.events = events;
        this.filter = null;
    }

    public MedicineCountService(List<EventVo> events, String filter) {
        this.events = events;
        this.filter = filter;

        parseFilter();
    }

    public int countMedicine() {
        int medicineCount = 0;

        for (EventVo event : events) {
            List<String> eventMedicines = EventDetailCollector.collectMedicinesOfEvent(event.getDescription());
            List<String> eventEffectiveness = EventDetailCollector.collectEffectivenessOfEvent(event.getDescription());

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

        Gson gson = new Gson();
        Type outerMapType = new TypeToken<Map<String, Object>>() {}.getType();
        Map<String, Object> filters = gson.fromJson(filter, outerMapType);

        if (filters.containsKey("effectiveness")) {
            String effectivenessString = filters.get("effectiveness").toString();
            Type nestedMapType = new TypeToken<Map<String, String>>() {}.getType();
            effectivenessFilterMap = gson.fromJson(effectivenessString, nestedMapType);
        }

        if (filters.containsKey("medicines")) {
            String medicinesString = filters.get("medicines").toString();
            medicineFilterSet = Arrays.stream(medicinesString.split(","))
                    .map(String::trim)
                    .filter(s -> !s.isEmpty())
                    .collect(Collectors.toSet());
        }
    }
}