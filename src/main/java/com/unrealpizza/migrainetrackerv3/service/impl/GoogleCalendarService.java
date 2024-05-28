package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.EventInserter;
import com.unrealpizza.migrainetrackerv3.dao.impl.EventsCollector;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.util.List;

public class GoogleCalendarService {

    private static final String GOOGLE_CALENDAR_ENDPOINT_COLLECT = "https://www.googleapis.com/calendar/v3/calendars/primary/events";
    private static final String GOOGLE_CALENDAR_MAX_RESULTS = "2500";
    public static final String GOOGLE_CALENDAR_ENDPOINT_INSERT = "https://www.googleapis.com/calendar/v3/calendars/primary/events?key=%s";

    public static  List<EventVo> collectEvents(String accessToken){

        List<EventVo> eventList;

        try {

            EventsCollector eventsCollector = new EventsCollector(accessToken, GOOGLE_CALENDAR_ENDPOINT_COLLECT, GOOGLE_CALENDAR_MAX_RESULTS);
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

            EventInserter eventInserter = new EventInserter(accessToken, GOOGLE_CALENDAR_ENDPOINT_INSERT);
            HttpURLConnection urlConnection = eventInserter.generateHttpUrlConnection();
            eventInserter.sendEvent(event, urlConnection);
            System.out.println(eventInserter.retrieveResponse(urlConnection));
        } catch (IOException e) {

            throw new RuntimeException(e);
        }
    }
}
