package com.unrealpizza.migrainetrackerv3.domain;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

public final class MedicineDoses {

    private MedicineDoses() {
    }

    public static Map<String, Integer> collect(Map<String, Integer> doses) {
        return collect(doses, false);
    }

    public static Map<String, Integer> collectNormalized(Map<String, Integer> doses) {
        return collect(doses, true);
    }

    public static Map<String, Integer> fromStored(Object value) {
        if (!(value instanceof Map<?, ?> source)) {
            return Map.of();
        }

        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Map.Entry<?, ?> entry : source.entrySet()) {
            if (!(entry.getKey() instanceof String abbreviation) || !(entry.getValue() instanceof Number number)) {
                continue;
            }
            counts.put(abbreviation, number.intValue());
        }
        return counts;
    }

    private static Map<String, Integer> collect(Map<String, Integer> doses, boolean lowerCase) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (doses == null) {
            return counts;
        }

        for (Map.Entry<String, Integer> entry : doses.entrySet()) {
            String abbreviation = entry.getKey() == null ? "" : entry.getKey().trim();
            if (lowerCase) {
                abbreviation = abbreviation.toLowerCase(Locale.ROOT);
            }
            Integer doseCount = entry.getValue();
            if (abbreviation.isEmpty() || abbreviation.equalsIgnoreCase("none") || doseCount == null || doseCount <= 0) {
                continue;
            }
            counts.merge(abbreviation, doseCount, Integer::sum);
        }
        return counts;
    }
}
