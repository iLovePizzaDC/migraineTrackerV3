package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.lang.reflect.Type;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class MedicineCountService {

    private final List<EventVo> events;
    private final String filter;

    public MedicineCountService(List<EventVo> events) {

        this.events = events;
        this.filter = null;
    }

    public MedicineCountService(List<EventVo> events, String filter) {

        this.events = events;
        this.filter = filter;
    }

    public int countMedicine() {

        Map<String, String> effectivenessFilterList = getEffectivenessFilterList();
        int medicineCount = 0;

        for (EventVo event : events) {

            List<String> eventMedicines = EventDetailCollector.collectMedicinesOfEvent(event.getDescription());
            List<String> eventEffectiveness = EventDetailCollector.collectEffectivenessOfEvent(event.getDescription());

            for(int index = 0; index < eventMedicines.size(); index++){

                if(effectivenessFilterList == null || Objects.equals(effectivenessFilterList.get(eventMedicines.get(index)), eventEffectiveness.get(index))) {

                    medicineCount++;
                }
            }
        }

        return medicineCount;
    }

    private Map<String, String> getEffectivenessFilterList() {

        if (filter == null || filter.isEmpty()) {

            return null;
        }

        Gson gson = new Gson();
        Type outerMapType = new TypeToken<Map<String, Object>>(){}.getType();
        Map<String, Object> filters = gson.fromJson(filter, outerMapType);


        if(filters.containsKey("effectiveness")){

            String effectivenessString = filters.get("effectiveness").toString();
            Type nestedMapType = new TypeToken<Map<String, String>>(){}.getType();

            return gson.fromJson(effectivenessString, nestedMapType);
        }

        return null;
    }
}
