package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.client.GoogleCalendarClient;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class GoogleCalendarService {
    @Value("${google.calendar.max-results.value}")
    private String googleCalendarMaxResults;

    private final GoogleCalendarClient googleCalendarClient;

    public GoogleCalendarService(GoogleCalendarClient googleCalendarClient) {
        this.googleCalendarClient = googleCalendarClient;
    }

    @Cacheable(
            value = "events",
            key = "#userContext.userId",
            unless = "#result == null || #result.isEmpty()"
    )
    public List<EventVo> collectEvents(UserContext userContext, Instant timeMin, Instant timeMax){
        return googleCalendarClient.collectEvents(googleCalendarMaxResults, userContext.accessToken(), timeMin, timeMax);
    }

    @CacheEvict(value = "events", key = "#userContext.userId")
    public EventVo insertEvent(UserContext userContext, MigraineEventRequestVo migraineEventRequest, String date) {
        EventEditorService eventEditorService = new EventEditorService(migraineEventRequest, date);
        EventVo event = eventEditorService.generateInsertEvent();

        return googleCalendarClient.insertEvent(userContext.accessToken(), event);
    }

    @CacheEvict(value = "events", key = "#userContext.userId")
    public void removeEvent(UserContext userContext, String eventId) {
        googleCalendarClient.deleteEvent(eventId, userContext.accessToken());
    }

    public int countMigraineEvents(UserContext userContext, Instant timeMin, Instant timeMax, String filter) {
        List<EventVo> events = collectEvents(userContext, timeMin, timeMax);

        EventFilter eventFilter = (filter == null)
                ? new EventFilter(events)
                : new EventFilter(events, filter);

        return eventFilter.filterMigraineEvents().size();
    }
}
