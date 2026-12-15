package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CalendarEventServiceTest {

    private final GoogleCalendarService googleCalendarService = mock(GoogleCalendarService.class);
    private final CalendarEventService calendarEventService = new CalendarEventService(googleCalendarService, null);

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

    private EventDto event(String summary) {
        EventDto event = new EventDto();
        event.setSummary(summary);
        return event;
    }
}
