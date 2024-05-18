package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.*;
import com.unrealpizza.migrainetrackerv3.dao.impl.EventsCollector;
import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.io.IOException;
import java.net.HttpURLConnection;
import java.net.URISyntaxException;
import java.util.List;

public class GoogleCalendarService {

    private static final String GOOGLE_CALENDAR_ENDPOINT = "https://www.googleapis.com/calendar/v3/calendars/primary/events";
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
}
