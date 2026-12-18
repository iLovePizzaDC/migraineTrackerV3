package com.unrealpizza.migrainetrackerv3.domain;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;

import java.util.List;
import java.util.Map;
import java.util.Set;

public class MedicineCounter {

    private final List<EventDto> events;
    private final String filter;

    private Set<String> medicineFilterSet = null;
    private String effectivenessFilter = null;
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
            Map<String, Object> details = EventDetails.canonicalDetails(event.getDescription());
            Map<String, Integer> doses = MedicineDoses.fromStored(details.get("medicine"));
            Map<String, Integer> effective = MedicineDoses.fromStored(details.get("effectiveness"));

            for (Map.Entry<String, Integer> entry : doses.entrySet()) {
                String medicine = entry.getKey();
                if (medicineFilterSet != null && !medicineFilterSet.contains(medicine)) {
                    continue;
                }

                int taken = entry.getValue();
                int worked = effective.getOrDefault(medicine, 0);
                medicineCount += matchingDoses(medicine, taken, worked);
            }
        }

        return medicineCount;
    }

    private int matchingDoses(String medicine, int taken, int worked) {
        String expected = effectivenessFilter;
        if (expected == null && effectivenessFilterMap != null) {
            expected = effectivenessFilterMap.get(medicine);
            if (expected == null) {
                return 0;
            }
        }
        if (expected == null) {
            return taken;
        }
        if ("yes".equalsIgnoreCase(expected)) {
            return worked;
        }
        if ("no".equalsIgnoreCase(expected)) {
            return Math.max(0, taken - worked);
        }
        return 0;
    }

    private void parseFilter() {
        if (filter == null || filter.isEmpty()) {
            return;
        }

        EventFilterQuery query = EventFilterQuery.parse(filter);
        effectivenessFilter = query.effectiveness();
        effectivenessFilterMap = query.effectivenessByMedicine();
        medicineFilterSet = query.medicineNames();
    }
}