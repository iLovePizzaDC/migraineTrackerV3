package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.capi.MigraineEventRequest;
import org.springframework.stereotype.Service;

@Service
public class EventEditorService {
    private final MigraineEventRequest migraineEventRequest;
    private final String date;
    private final EventFactory eventFactory;

    public EventEditorService(MigraineEventRequest migraineEventRequest, String date) {
        this.migraineEventRequest = migraineEventRequest;
        this.date = date;
        this.eventFactory = new EventFactory();
    }

    public Event generateInsertEvent() {
        return eventFactory.createEvent(date, migraineEventRequest);
    }
}