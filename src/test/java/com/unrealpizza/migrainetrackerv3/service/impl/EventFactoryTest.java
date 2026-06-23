package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.DurationRequest;
import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.capi.MigraineEventRequest;
import com.unrealpizza.migrainetrackerv3.model.impl.DurationRequestVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class EventFactoryTest {

    @Test
    void createEvent() {

        // given
        DurationRequest durationRequest = new DurationRequestVo();
        durationRequest.setStart("10");
        durationRequest.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(durationRequest);

        String date = "2023-01-01";
        MigraineEventRequest request = new MigraineEventRequestVo();
        request.setDuration(durations);
        request.setIntensity("high");
        request.setSymptoms(new String[]{"noi", "lig", "vis"});
        request.setMedicine("at,st");
        request.setEffectiveness("no,yes");
        request.setAccessToken("[ACCESS_TOKEN]");

        // when
        EventFactory eventFactory = new EventFactory();
        Event event = eventFactory.createEvent(date, request);

        // then
        Assertions.assertEquals("{\"duration\":[{\"start\":\"10\",\"end\":\"17\"}],\"intensity\":\"high\",\"symptoms\":[\"noi\",\"lig\",\"vis\"],\"medicine\":\"at,st\",\"effectiveness\":\"no,yes\",\"accessToken\":\"[ACCESS_TOKEN]\"}", event.getDescription());
    }
}