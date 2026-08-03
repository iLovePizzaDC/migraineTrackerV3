package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.client.GoogleCalendarClient;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GoogleCalendarService {

    private final GoogleTokenService googleTokenService;
    private final GoogleCalendarClient googleCalendarClient;
    private final EventFactory eventFactory;

    @Value("${google.calendar.max-results.value}")
    private String googleCalendarMaxResults;

    public GoogleCalendarService(GoogleTokenService googleTokenService, GoogleCalendarClient googleCalendarClient, EventFactory eventFactory) {
        this.googleTokenService = googleTokenService;
        this.googleCalendarClient = googleCalendarClient;
        this.eventFactory = eventFactory;
    }

    public List<EventDto> collectEvents(Integer userId, Instant timeMin, Instant timeMax) {
        String accessToken = googleTokenService.getValidAccessToken(userId);

        return googleCalendarClient.collectEvents(googleCalendarMaxResults, accessToken, timeMin, timeMax);
    }

    public List<EventDto> collectRecurringEvents(Integer userId) {
        String accessToken = googleTokenService.getValidAccessToken(userId);

        return googleCalendarClient.collectRecurringEvents(googleCalendarMaxResults, accessToken);
    }

    public EventDto insertEvent(Integer userId, MigraineEventRequestDto migraineEventRequest, String date) {
        String accessToken = googleTokenService.getValidAccessToken(userId);
        EventEditorService eventEditorService = new EventEditorService(migraineEventRequest, date, eventFactory);
        EventDto event = eventEditorService.generateInsertEvent();

        return googleCalendarClient.insertEvent(accessToken, event);
    }

    public void removeEvent(Integer userId, String eventId) {
        String accessToken = googleTokenService.getValidAccessToken(userId);

        googleCalendarClient.deleteEvent(eventId, accessToken);
    }

    public int countMigraineEvents(Integer userId, Instant timeMin, Instant timeMax, String filter) {
        List<EventDto> events = collectEvents(userId, timeMin, timeMax);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, filter);

        return eventFilter.filterMigraineEvents().size();
    }
}