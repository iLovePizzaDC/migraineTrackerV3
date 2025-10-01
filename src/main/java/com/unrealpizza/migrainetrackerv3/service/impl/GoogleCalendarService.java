package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.EventInserter;
import com.unrealpizza.migrainetrackerv3.dao.impl.EventRemover;
import com.unrealpizza.migrainetrackerv3.dao.impl.EventsCollector;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;

@Service
public class GoogleCalendarService {
    @Value("${google.calendar.endpoint.post}")
    private String googleCalendarListEndpoint;

    @Value("${google.calendar.endpoint.get}")
    private String googleCalendarInsertEndpoint;

    @Value("${google.calendar.max-results.value}")
    private String googleCalendarMaxResults;

    private static final Logger LOGGER = Logger.getLogger(GoogleCalendarService.class.getName());
    private final EventsCollector eventsCollector;
    private final EventInserter eventInserter;
    private final EventRemover eventRemover;

    public GoogleCalendarService(EventsCollector eventsCollector, EventInserter eventInserter, EventRemover eventRemover) {
        this.eventsCollector = eventsCollector;
        this.eventInserter = eventInserter;
        this.eventRemover = eventRemover;
    }

    public List<EventVo> collectEvents(String accessToken){
        List<EventVo> eventList;

        try {
            HttpURLConnection urlConnection = eventsCollector.generateHttpUrlConnection(googleCalendarListEndpoint, googleCalendarMaxResults, accessToken);
            eventList = eventsCollector.extractEvents(urlConnection);
            urlConnection.disconnect();
        } catch (IOException | URISyntaxException e) {
            throw new RuntimeException(e);
        }

        return eventList;
    }

    public EventVo insertEvent(MigraineEventRequestVo migraineEventRequest, String date, String accessToken) {
        EventEditorService eventEditorService = new EventEditorService(migraineEventRequest, date);
        EventVo event = eventEditorService.generateInsertEvent();

        try {
            HttpURLConnection urlConnection = eventInserter.generateHttpUrlConnection(googleCalendarInsertEndpoint, accessToken);
            eventInserter.sendEvent(event, urlConnection);

            int responseCode = urlConnection.getResponseCode();
            StringBuilder response = eventInserter.retrieveResponse(urlConnection);

            if (responseCode >= 200 && responseCode < 300) {
                return event;
            } else {
                throw new RuntimeException("Error while posting event: " + response);
            }
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public void removeEvent(String eventId, String accessToken) {
        try {
            HttpURLConnection urlConnection = eventRemover.generateHttpUrlConnection(googleCalendarInsertEndpoint, eventId, accessToken);

            int responseCode = urlConnection.getResponseCode();
            if (responseCode == 204) {
                LOGGER.log(Level.INFO, "Event successfully deleted: {0}", eventId);
            } else {
                String errorResponse = eventRemover.retrieveResponse(urlConnection);
                LOGGER.log(Level.SEVERE, "Failed to delete event. Response: {0}" + errorResponse);
            }

            urlConnection.disconnect();
        } catch (IOException e) {
            throw new RuntimeException("Failed to remove event", e);
        }
    }
}
