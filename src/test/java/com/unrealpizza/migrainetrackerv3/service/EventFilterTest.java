package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.EventFilter;
import com.unrealpizza.migrainetrackerv3.domain.EventSummary;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.util.EventEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class EventFilterTest {

    @Test
    void filterMigraineEventsKeepsASummaryThatContainsMigraine() {
        EventDto migraine = new EventDto();
        migraine.setSummary("Morning " + EventSummary.MIGRAINE);
        EventDto dentist = new EventDto();
        dentist.setSummary("Dentist");

        List<EventDto> matches = new EventFilter(List.of(migraine, dentist)).filterMigraineEvents();

        Assertions.assertEquals(List.of(migraine), matches);
    }

    @Test
    void filterMigraineEvents_without_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList);
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }

    @Test
    void filterMigraineEvents_without_filter_and_private_event() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("[private event]", "2023-01-01", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList);
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_one_medicine_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt,at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList, "{\"medicines\": \"at\"}");
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }

    @Test
    void filterMigraineEvents_with_multiple_medicine_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt,at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList, "{\"medicines\": \"at,zt-smt\"}");
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }

    @Test
    void filterMigraineEvents_with_intensity_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "medium", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "low", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "medium", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList, "{\"intensity\": \"medium\"}");
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_one_symptoms_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig,vom", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "vom", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList, "{\"symptoms\": \"vom\"}");
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(2, actual.size());
    }

    @Test
    void filterMigraineEvents_with_multiple_symptoms_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "noi,lig,nau", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig,vom,nau", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig,nau,vom", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        EventFilter EventFilter = new EventFilter(eventList, "{\"symptoms\": \"nau,vom\"}");
        List<EventDto> actual = EventFilter.filterMigraineEvents();

        // then
        Assertions.assertEquals(3, actual.size());
    }
}