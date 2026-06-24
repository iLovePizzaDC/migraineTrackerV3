package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dto.DurationRequestDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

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
        request.setMedicine("at,st");
        request.setEffectiveness("no,yes");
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
                  "medicine": "at,st",
                  "effectiveness": "no,yes",
                  "accessToken": "[ACCESS_TOKEN]"
                }
                """);

        Assertions.assertEquals(expected, actual);
    }
}