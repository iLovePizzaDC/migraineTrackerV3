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
            Map<String, Integer> doses = integerMap(details.get("medicine"));
            Map<String, Integer> effective = integerMap(details.get("effectiveness"));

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

    private static Map<String, Integer> integerMap(Object value) {
        if (!(value instanceof Map<?, ?> source)) {
            return Map.of();
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            if (!(entry.getKey() instanceof String key) || !(entry.getValue() instanceof Number number)) {
                continue;
            }
            counts.put(key, number.intValue());
        }
        return counts;
    }

    private void parseFilter() {
        if (filter == null || filter.isEmpty()) {
            return;
        }

        try {
            Map<String, Object> filters = JSON_MAPPER.readValue(filter, new TypeReference<>() {
            });

            if (filters.containsKey("effectiveness")) {
                Object effectiveness = filters.get("effectiveness");
                if (effectiveness instanceof String value) {
                    String normalized = value.trim().toLowerCase();
                    if ("yes".equals(normalized) || "no".equals(normalized)) {
                        effectivenessFilter = normalized;
                    }
                } else if (effectiveness != null) {
                    effectivenessFilterMap = JSON_MAPPER.convertValue(
                            effectiveness,
                            new TypeReference<Map<String, String>>() {
                            }
                    );
                }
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