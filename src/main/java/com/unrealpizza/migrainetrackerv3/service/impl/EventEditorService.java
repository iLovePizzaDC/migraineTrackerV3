package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import org.springframework.stereotype.Service;

@Service
public class EventEditorService {
    private final MigraineEventRequestDto migraineEventRequest;
    private final String date;
    private final EventFactory eventFactory;

    public EventEditorService(MigraineEventRequestDto migraineEventRequest, String date) {
        this.migraineEventRequest = migraineEventRequest;
        this.date = date;
        this.eventFactory = new EventFactory();
    }

    public EventDto generateInsertEvent() {
        return eventFactory.createEvent(date, migraineEventRequest);
    }
}