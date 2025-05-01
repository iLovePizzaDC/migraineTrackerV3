package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.util.EventEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class EventFilterServiceTest {

    @Test
    void filterMigraineEvents_without_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList);
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }

    @Test
    void filterMigraineEvents_without_filter_and_private_event() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("[private event]", "2023-01-01", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList);
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_one_medicine_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt,at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList, "{\"medicines\": \"at\"}");
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }

    @Test
    void filterMigraineEvents_with_multiple_medicine_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt,at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList, "{\"medicines\": \"at,zt-smt\"}");
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }

    @Test
    void filterMigraineEvents_with_intensity_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "medium", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "low", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "medium", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList, "{\"intensity\": \"medium\"}");
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_one_symptoms_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig,vom", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "vom", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList, "{\"symptoms\": \"vom\"}");
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_multiple_symptoms_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig,vom", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "noi,lig,nau", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig,vom,nau", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig,nau,vom", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList, "{\"symptoms\": \"nau,vom\"}");
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_date_filter() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig,vom", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "noi,lig,nau", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig,vom,nau", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig,nau,vom", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilterService eventFilterService = new EventFilterService(eventList, "{\"startDate\": \"2023-01-01\", \"endDate\": \"2023-01-02\"}");
        List<EventVo> actual = eventFilterService.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }
}