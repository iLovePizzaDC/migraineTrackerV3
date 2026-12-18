package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Instant;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CalendarEventServiceTest {

    private final GoogleCalendarService googleCalendarService = mock(GoogleCalendarService.class);
    private final MedicineStockService medicineStockService = mock(MedicineStockService.class);
    private final CalendarEventService calendarEventService = new CalendarEventService(
            googleCalendarService,
            null,
            medicineStockService
    );

    @Test
    void migraineEventsUseBerlinDayBoundsAndDropOtherSummaries() {
        EventDto migraine = event("Migraine");
        EventDto dentist = event("Dentist");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(migraine, dentist));

        LocalDate from = LocalDate.of(2024, 1, 1);
        LocalDate to = LocalDate.of(2024, 1, 2);
        List<EventDto> events = calendarEventService.migraineEvents(7, from, to, null);

        assertEquals(List.of(migraine), events);
        verify(googleCalendarService).collectEvents(
                7,
                DateHelper.startOfDay(from),
                DateHelper.startOfNextDay(to)
        );
    }

    @Test
    void migraineEventsSendTheCanonicalDescription() {
        EventDto migraine = event("Migraine");
        migraine.setDescription("MED:\"st,st\";EFF:\"yes,yes\";INT:\"high\";SYM:\"noi\";PD:\"10h-12h\";");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(migraine));

        List<EventDto> events = calendarEventService.migraineEvents(
                7,
                LocalDate.of(2024, 1, 1),
                LocalDate.of(2024, 1, 1),
                null
        );

        JsonNode description = JsonMapper.builder().build().valueToTree(events.getFirst().getDescription());
        assertEquals(2, description.get("medicine").get("st").asInt());
        assertEquals(2, description.get("effectiveness").get("st").asInt());
        assertEquals("10", description.get("duration").get(0).get("start").asString());
    }

    @Test
    void prophylaxisEventsKeepMedicationAndDose() {
        EventDto prophylaxis = event("Prophylaxis");
        prophylaxis.setDescription("{\"medication\":\"Aimovig\",\"dose\":\"70mg\"}");
        EventDto migraine = event("Migraine");
        when(googleCalendarService.collectRecurringEvents(7)).thenReturn(List.of(prophylaxis, migraine));

        List<EventDto> events = calendarEventService.prophylaxisEvents(7);

        assertEquals(List.of(prophylaxis), events);
        JsonNode description = JsonMapper.builder().build().valueToTree(events.getFirst().getDescription());
        assertEquals("Aimovig", description.get("medication").asString());
        assertEquals("70mg", description.get("dose").asString());
    }

    @Test
    void prophylaxisEventsKeepAnObjectDescription() {
        EventDto prophylaxis = event("Prophylaxis");
        Map<String, String> description = Map.of("medication", "Aimovig", "dose", "70mg");
        prophylaxis.setDescription(description);
        when(googleCalendarService.collectRecurringEvents(7)).thenReturn(List.of(prophylaxis));

        List<EventDto> events = calendarEventService.prophylaxisEvents(7);

        assertEquals(description, events.getFirst().getDescription());
    }

    @Test
    void saveMigraineEventInsertsTheNewEntryBeforeRemovingThePreviousOne() {
        EventDto previous = event("Migraine");
        previous.setId("old-event");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(previous));

        MigraineEventRequestDto request = new MigraineEventRequestDto();
        EventDto created = event("Migraine");
        created.setId("new-event");
        when(googleCalendarService.insertEvent(7, request, "2024-01-02")).thenReturn(created);

        LocalDate date = LocalDate.of(2024, 1, 2);
        EventDto saved = calendarEventService.saveMigraineEvent(7, date, request);

        assertEquals(created, saved);
        var order = inOrder(googleCalendarService);
        order.verify(googleCalendarService).insertEvent(7, request, "2024-01-02");
        order.verify(googleCalendarService).removeEvent(7, "old-event");
    }

    @Test
    void deleteMigraineEventRemovesTheEntryForThatDay() {
        EventDto migraine = event("Migraine");
        migraine.setId("event-1");
        EventDto dentist = event("Dentist");
        dentist.setId("dentist");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(dentist, migraine));

        LocalDate date = LocalDate.of(2024, 1, 2);
        calendarEventService.deleteMigraineEvent(7, date);

        verify(googleCalendarService).collectEvents(
                7,
                DateHelper.startOfDay(date),
                DateHelper.startOfNextDay(date)
        );
        verify(googleCalendarService).removeEvent(7, "event-1");
    }

    @Test
    void deleteMigraineEventLeavesTheCalendarUntouchedWhenTheDayIsEmpty() {
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of());

        calendarEventService.deleteMigraineEvent(7, LocalDate.of(2024, 1, 2));

        verify(googleCalendarService, never()).removeEvent(any(), any());
    }

    @Test
    void midasScoreCountsEachCriterionFromASingleCalendarFetch() {
        EventDto event = event("Migraine");
        event.setDescription("{\"midas\":{\"workMissed\":true,\"socialMissed\":true}}");
        when(googleCalendarService.collectEvents(eq(7), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(event));

        int score = calendarEventService.midasScore(7, LocalDate.of(2024, 3, 15));

        assertEquals(2, score);
        verify(googleCalendarService).collectEvents(
                7,
                DateHelper.startOfDay(LocalDate.of(2024, 1, 1)),
                DateHelper.startOfNextDay(LocalDate.of(2024, 3, 31))
        );
    }

    @Test
    void saveMigraineEventAdjustsStockBeforeReplacingTheDay() {
        EventDto previous = event("Migraine");
        previous.setId("event-1");
        previous.setDescription("{\"medicine\":\"ibu,ibu\"}");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(previous));

        MigraineEventRequestDto request = new MigraineEventRequestDto();
        Map<String, Integer> medicine = new LinkedHashMap<>();
        medicine.put("ibu", 3);
        medicine.put("suma", 1);
        request.setMedicine(medicine);
        EventDto created = event("Migraine");
        when(googleCalendarService.insertEvent(7, request, "2024-01-02")).thenReturn(created);

        LocalDate date = LocalDate.of(2024, 1, 2);
        EventDto saved = calendarEventService.saveMigraineEvent(7, date, request);

        assertEquals(created, saved);
        var order = inOrder(medicineStockService, googleCalendarService);
        order.verify(medicineStockService).applyTakenDifference(
                7,
                List.of("ibu", "ibu"),
                List.of("ibu", "ibu", "ibu", "suma")
        );
        order.verify(googleCalendarService).insertEvent(7, request, "2024-01-02");
        order.verify(googleCalendarService).removeEvent(7, "event-1");
    }

    @Test
    void deleteMigraineEventReturnsItsMedicinesBeforeRemovingIt() {
        EventDto previous = event("Migraine");
        previous.setId("event-1");
        previous.setDescription("{\"medicine\":\"ibu,suma\"}");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(previous));

        calendarEventService.deleteMigraineEvent(7, LocalDate.of(2024, 1, 2));

        var order = inOrder(medicineStockService, googleCalendarService);
        order.verify(medicineStockService).applyTakenDifference(7, List.of("ibu", "suma"), List.of());
        order.verify(googleCalendarService).removeEvent(7, "event-1");
        verify(googleCalendarService, never()).insertEvent(any(), any(), any());
    }

    private EventDto event(String summary) {
        EventDto event = new EventDto();
        event.setSummary(summary);
        return event;
    }
}
