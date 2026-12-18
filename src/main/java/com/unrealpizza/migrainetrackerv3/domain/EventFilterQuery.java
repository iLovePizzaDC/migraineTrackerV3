package com.unrealpizza.migrainetrackerv3.domain;

import com.unrealpizza.migrainetrackerv3.exception.InvalidRequestException;
import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.util.Arrays;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

public final class EventFilterQuery {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final String filter;
    private final Map<String, Object> values;

    private EventFilterQuery(String filter, Map<String, Object> values) {
        this.filter = filter;
        this.values = values;
    }

    public static EventFilterQuery parse(String filter) {
        try {
            Map<String, Object> values = JSON_MAPPER.readValue(filter, new TypeReference<>() {
            });
            return new EventFilterQuery(filter, values);
        } catch (Exception cause) {
            throw invalid(filter, cause);
        }
    }

    public Map<String, String> texts() {
        try {
            return JSON_MAPPER.readValue(filter, new TypeReference<>() {
            });
        } catch (Exception cause) {
            throw invalid(filter, cause);
        }
    }

    public String effectiveness() {
        Object effectiveness = values.get("effectiveness");
        if (!(effectiveness instanceof String value)) {
            return null;
        }

        String normalized = value.trim().toLowerCase(Locale.ROOT);
        if ("yes".equals(normalized) || "no".equals(normalized)) {
            return normalized;
        }
        return null;
    }

    public Map<String, String> effectivenessByMedicine() {
        Object effectiveness = values.get("effectiveness");
        if (effectiveness == null || effectiveness instanceof String) {
            return null;
        }

        return JSON_MAPPER.convertValue(effectiveness, new TypeReference<>() {
        });
    }

    public Set<String> medicineNames() {
        if (!values.containsKey("medicines")) {
            return null;
        }

        return Arrays.stream(values.get("medicines").toString().split(","))
                .map(String::trim)
                .filter(token -> !token.isEmpty())
                .collect(Collectors.toSet());
    }

    private static InvalidRequestException invalid(String filter, Exception cause) {
        return new InvalidRequestException("Invalid filter JSON: " + filter, cause);
    }
}
