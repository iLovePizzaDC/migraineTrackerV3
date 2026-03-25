package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.client.GoogleCalendarClient;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.GoogleTokenService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GoogleCalendarService {
    @Value("${google.calendar.max-results.value}")
    private String googleCalendarMaxResults;

    private final GoogleTokenService googleTokenService;
    private final GoogleCalendarClient googleCalendarClient;

    public GoogleCalendarService(GoogleTokenService googleTokenService, GoogleCalendarClient googleCalendarClient) {
        this.googleTokenService = googleTokenService;
        this.googleCalendarClient = googleCalendarClient;
    }

    public List<EventVo> collectEvents(Integer userId, Instant timeMin, Instant timeMax){
        String accessToken = googleTokenService.getValidAccessToken(userId);

        return googleCalendarClient.collectEvents(googleCalendarMaxResults, accessToken, timeMin, timeMax);
    }

    public EventVo insertEvent(Integer userId, MigraineEventRequestVo migraineEventRequest, String date) {
        String accessToken = googleTokenService.getValidAccessToken(userId);
        EventEditorService eventEditorService = new EventEditorService(migraineEventRequest, date);
        EventVo event = eventEditorService.generateInsertEvent();

        return googleCalendarClient.insertEvent(accessToken, event);
    }

    public void removeEvent(Integer userId, String eventId) {
        String accessToken = googleTokenService.getValidAccessToken(userId);

        googleCalendarClient.deleteEvent(eventId, accessToken);
    }

    public int countMigraineEvents(Integer userId, Instant timeMin, Instant timeMax, String filter) {
        List<EventVo> events = collectEvents(userId, timeMin, timeMax);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, filter);

        return eventFilter.filterMigraineEvents().size();
    }
}
