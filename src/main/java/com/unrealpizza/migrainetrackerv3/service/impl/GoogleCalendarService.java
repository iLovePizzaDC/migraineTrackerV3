package com.unrealpizza.migrainetrackerv3.service.impl;

public class GoogleCalendarService implements com.unrealpizza.migrainetrackerv3.service.capi.GoogleCalendarService {

    private static final String GOOGLE_CALENDAR_ENDPOINT = "https://www.googleapis.com/calendar/v3/calendars/primary/events";
    private static final String GOOGLE_CALENDAR_MAX_RESULTS = "2500";

    public GoogleCalendarService(String accessToken) {

    }
}
