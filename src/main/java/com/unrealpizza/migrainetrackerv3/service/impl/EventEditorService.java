package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import org.springframework.stereotype.Service;

@Service
public class EventEditorService {
    private final MigraineEventRequestVo migraineEventRequest;
    private final String date;
    private final EventFactory eventFactory;

    public EventEditorService(MigraineEventRequestVo migraineEventRequest, String date) {
        this.migraineEventRequest = migraineEventRequest;
        this.date = date;
        this.eventFactory = new EventFactory();
    }

    public EventVo generateInsertEvent() {
        return eventFactory.createEvent(date, migraineEventRequest);
    }
}