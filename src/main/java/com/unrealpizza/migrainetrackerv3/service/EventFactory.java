package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.DateDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.dto.RemindersDto;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
public class EventFactory {

    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final String SUMMARY = "Migraine";
    private static final String COLOR_ID = "3";
    private static final String VISIBILITY = "default";
    private static final String TRANSPARENCY = "transparent";

    private final JsonMapper jsonMapper;

    public EventFactory(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public EventDto createEvent(String startDate, MigraineEventRequestDto request) {
        LocalDate localDate = LocalDate.parse(startDate, FORMATTER);
        String endDate = localDate.plusDays(1).format(FORMATTER);

        EventDto event = new EventDto();
        event.setSummary(SUMMARY);
        event.setColorId(COLOR_ID);
        event.setVisibility(VISIBILITY);
        event.setTransparency(TRANSPARENCY);
        event.setStart(createDateVo(startDate));
        event.setEnd(createDateVo(endDate));

        try {
            event.setDescription(jsonMapper.writeValueAsString(descriptionOf(request)));
        } catch (JacksonException e) {
            throw new RuntimeException("Could not serialize request", e);
        }

        event.setReminders(createDefaultReminders());

        return event;
    }

    private static Map<String, Object> descriptionOf(MigraineEventRequestDto request) {
        Map<String, Object> description = new LinkedHashMap<>();
        if (request.getDuration() != null) {
            description.put("duration", request.getDuration());
        }
        if (request.getIntensity() != null) {
            description.put("intensity", request.getIntensity());
        }
        if (request.getSymptoms() != null) {
            description.put("symptoms", request.getSymptoms());
        }

        Map<String, Integer> medicine = countedMedicine(request.getMedicine());
        Map<String, String> effectiveness = effectivenessFor(medicine, request.getEffectiveness());
        if (!medicine.isEmpty()) {
            description.put("medicine", medicine);
        }
        if (!effectiveness.isEmpty()) {
            description.put("effectiveness", effectiveness);
        }
        if (request.getMidas() != null) {
            description.put("midas", request.getMidas());
        }

        return description;
    }

    private static Map<String, Integer> countedMedicine(Map<String, Integer> medicine) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (medicine == null) {
            return counts;
        }

        for (Map.Entry<String, Integer> entry : medicine.entrySet()) {
            String abbreviation = entry.getKey() == null ? "" : entry.getKey().trim();
            Integer doseCount = entry.getValue();
            if (abbreviation.isEmpty() || abbreviation.equalsIgnoreCase("none") || doseCount == null || doseCount <= 0) {
                continue;
            }
            counts.merge(abbreviation, doseCount, Integer::sum);
        }

        return counts;
    }

    private static Map<String, String> effectivenessFor(Map<String, Integer> medicine, Map<String, String> effectiveness) {
        Map<String, String> values = new LinkedHashMap<>();
        if (effectiveness == null) {
            return values;
        }

        for (String abbreviation : medicine.keySet()) {
            String effectivenessValue = effectiveness.get(abbreviation);
            if (effectivenessValue == null) {
                continue;
            }
            String normalizedEffectiveness = effectivenessValue.trim();
            if (!normalizedEffectiveness.isEmpty() && !normalizedEffectiveness.equalsIgnoreCase("none")) {
                values.put(abbreviation, normalizedEffectiveness);
            }
        }

        return values;
    }

    private DateDto createDateVo(String date) {
        DateDto dateVo = new DateDto();
        dateVo.setDate(date);

        return dateVo;
    }

    private RemindersDto createDefaultReminders() {
        RemindersDto reminders = new RemindersDto();
        reminders.setUseDefault(true);

        return reminders;
    }
}