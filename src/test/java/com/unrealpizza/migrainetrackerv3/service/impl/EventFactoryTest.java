package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class EventFactoryTest {

    @Test
    void createEvent() {

        // given
        String date = "2023-01-01";
        MigraineEventRequestVo request = new MigraineEventRequestVo();
        request.setDuration("10h-17h");
        request.setIntensity("high");
        request.setSymptoms("noi,lig,vis");
        request.setMedicine("at,st");
        request.setEffectiveness("no,yes");
        request.setAccessToken("[ACCESS_TOKEN]");

        // when
        EventFactory eventFactory = new EventFactory();
        EventVo event = eventFactory.createEvent(date, request);

        // then
        Assertions.assertEquals(event.getDescription(), "{\"duration\":\"10h-17h\",\"intensity\":\"high\",\"symptoms\":\"noi,lig,vis\",\"medicine\":\"at,st\",\"effectiveness\":\"no,yes\",\"accessToken\":\"[ACCESS_TOKEN]\"}");
    }
}