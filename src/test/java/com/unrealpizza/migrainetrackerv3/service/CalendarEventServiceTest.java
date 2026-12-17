package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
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
    void midasScoreCountsEachCriterionFromASingleCalendarFetch() {
        EventDto event = event("Migraine");
        event.setDescription("{\"midas\":{\"workMissed\":true,\"socialMissed\":true}}");
        when(googleCalendarService.collectEvents(eq(7), any(Instant.class), any(Instant.class)))
                .thenReturn(List.of(event));

        int score = calendarEventService.midasScore(7, LocalDate.of(2024, 3, 15));

        assertEquals(2, score);
        verify(googleCalendarService, times(1)).collectEvents(eq(7), any(Instant.class), any(Instant.class));
    }

    @Test
    void saveMigraineEventAdjustsStockBeforeReplacingTheDay() {
        EventDto previous = event("Migraine");
        previous.setId("event-1");
        previous.setDescription("{\"medicine\":\"ibu,ibu\"}");
        when(googleCalendarService.collectEvents(eq(7), any(), any())).thenReturn(List.of(previous));

        MigraineEventRequestDto request = new MigraineEventRequestDto();
        request.setMedicine("ibu,ibu,ibu,suma");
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
