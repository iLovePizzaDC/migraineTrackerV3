package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;

public class EventEditorService {
    private final MigraineEventRequestDto migraineEventRequest;
    private final String date;
    private final EventFactory eventFactory;

    public EventEditorService(MigraineEventRequestDto migraineEventRequest, String date, EventFactory eventFactory) {
        this.migraineEventRequest = migraineEventRequest;
        this.date = date;
        this.eventFactory = eventFactory;
    }

    public EventDto generateInsertEvent() {
        return eventFactory.createEvent(date, migraineEventRequest);
    }
}