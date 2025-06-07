package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.EventInserter;
import com.unrealpizza.migrainetrackerv3.dao.impl.EventRemover;
import com.unrealpizza.migrainetrackerv3.dao.impl.EventsCollector;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.util.List;

public class GoogleCalendarService {

    public static final String GOOGLE_CALENDAR_ENDPOINT = "https://www.googleapis.com/calendar/v3/calendars/primary/events?key=%s";
    private static final String GOOGLE_CALENDAR_MAX_RESULTS = "2500";

    public static  List<EventVo> collectEvents(String accessToken){

        List<EventVo> eventList;

        try {

            EventsCollector eventsCollector = new EventsCollector(accessToken, GOOGLE_CALENDAR_ENDPOINT, GOOGLE_CALENDAR_MAX_RESULTS);
            HttpURLConnection urlConnection = eventsCollector.generateHttpUrlConnection();
            eventList = eventsCollector.extractEvents(urlConnection);
            urlConnection.disconnect();
        } catch (IOException | URISyntaxException e) {

            throw new RuntimeException(e);
        }

        return eventList;
    }

    public static void insertEvent(MigraineEventRequestVo migraineEventRequest, String date, String accessToken) {

        EventEditorService eventEditorService = new EventEditorService(migraineEventRequest, date);
        EventVo event = eventEditorService.generateInsertEvent();

        try {

            EventInserter eventInserter = new EventInserter(accessToken, GOOGLE_CALENDAR_ENDPOINT);
            HttpURLConnection urlConnection = eventInserter.generateHttpUrlConnection();
            eventInserter.sendEvent(event, urlConnection);
            System.out.println(eventInserter.retrieveResponse(urlConnection));
        } catch (IOException e) {

            throw new RuntimeException(e);
        }
    }

    public static void removeEvent(String eventId, String accessToken) {

        try {

            String endpoint = GOOGLE_CALENDAR_ENDPOINT.replace("?key=%s", "");
            EventRemover eventRemover = new EventRemover(accessToken, endpoint);
            HttpURLConnection urlConnection = eventRemover.generateHttpUrlConnection(eventId);

            int responseCode = urlConnection.getResponseCode();

            if (responseCode == 204) {

                System.out.println("Event successfully deleted: " + eventId);
            } else {

                String errorResponse = eventRemover.retrieveResponse(urlConnection);
                System.err.println("Failed to delete event. Response: " + errorResponse);
            }

            urlConnection.disconnect();
        } catch (IOException e) {

            throw new RuntimeException("Failed to remove event", e);
        }
    }
}
