package com.unrealpizza.migrainetrackerv3.util;

import com.unrealpizza.migrainetrackerv3.dto.DurationRequestDto;
import tools.jackson.databind.json.JsonMapper;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class DescriptionEditor {
    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final String[] medicine;
    private final String[] effectiveness;
    private final String intensity;
    private final String[] symptoms;
    private final List<DurationRequestDto> duration;

    public DescriptionEditor(String[] medicine, String[] effectiveness, String intensity, String[] symptoms, List<DurationRequestDto> duration) {
        this.medicine = medicine;
        this.effectiveness = effectiveness;
        this.intensity = intensity;
        this.symptoms = symptoms;
        this.duration = duration;
    }

    public String getDescription() {
        Map<String, Object> description = new LinkedHashMap<>();
        description.put("medicine", medicine);
        description.put("effectiveness", effectiveness);
        description.put("intensity", intensity);
        description.put("symptoms", symptoms);
        description.put("duration", duration);

        return JSON_MAPPER.writeValueAsString(description);
    }
}