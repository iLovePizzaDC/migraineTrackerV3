package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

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

        List<String> medicineFilterList = getMedicineFilterList();
        int medicineCount = 0;

        for (EventVo event : events) {

            List<String> eventMedicines = EventDetailCollector.collectMedicinesOfEvent(event.getDescription());

            for (String medicineCode : eventMedicines) {

                if (medicineFilterList == null || medicineFilterList.contains(medicineCode)) {

                    medicineCount++;
                }
            }
        }

        return medicineCount;
    }

    private List<String> getMedicineFilterList() {

        if (filter == null || filter.isEmpty()) {

            return null;
        }

        Gson gson = new Gson();
        Type mapType = new TypeToken<Map<String, String>>(){}.getType();
        Map<String, String> filters = gson.fromJson(filter, mapType);
        String medicineFilter = filters.get("medicines");

        if (medicineFilter != null && !medicineFilter.isEmpty()) {

            return Arrays.asList(medicineFilter.split(","));
        }

        return null;
    }
}
