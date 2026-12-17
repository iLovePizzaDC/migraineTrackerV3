package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.DurationRequestDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class EventFactoryTest {

    private final JsonMapper jsonMapper = JsonMapper.builder().build();

    @Test
    void createEvent() {

        // given
        DurationRequestDto durationRequest = new DurationRequestDto();
        durationRequest.setStart("10");
        durationRequest.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(durationRequest);

        String date = "2023-01-01";
        MigraineEventRequestDto request = new MigraineEventRequestDto();
        request.setDuration(durations);
        request.setIntensity("high");
        request.setSymptoms(new String[]{"noi", "lig", "vis"});
        request.setMedicine(Map.of("at", 1, "st", 1));
        request.setEffectiveness(Map.of("at", "no", "st", "yes"));
        request.setAccessToken("[ACCESS_TOKEN]");

        // when
        EventFactory eventFactory = new EventFactory(jsonMapper);
        EventDto event = eventFactory.createEvent(date, request);

        JsonNode actual = jsonMapper.readTree(event.getDescription());

        JsonNode expected = jsonMapper.readTree("""
                {
                  "duration": [{"start": "10", "end": "17"}],
                  "intensity": "high",
                  "symptoms": ["noi", "lig", "vis"],
                  "medicine": {"at": 1, "st": 1},
                  "effectiveness": {"at": "no", "st": "yes"}
                }
                """);

        Assertions.assertEquals(expected, actual);
    }

    @Test
    void createEventCountsRepeatedMedicine() {
        MigraineEventRequestDto request = new MigraineEventRequestDto();
        request.setMedicine(Map.of("st", 3, "suma", 1));
        request.setEffectiveness(Map.of("st", "yes", "suma", "no"));

        EventFactory eventFactory = new EventFactory(jsonMapper);
        EventDto event = eventFactory.createEvent("2023-01-01", request);

        JsonNode actual = jsonMapper.readTree(event.getDescription());
        JsonNode expected = jsonMapper.readTree("""
                {
                  "medicine": {"st": 3, "suma": 1},
                  "effectiveness": {"st": "yes", "suma": "no"}
                }
                """);

        Assertions.assertEquals(expected, actual);
    }
}