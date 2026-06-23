package com.unrealpizza.migrainetrackerv3.util;

import com.unrealpizza.migrainetrackerv3.model.capi.Date;
import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.impl.DateVo;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

public class EventEditor {

    private final String summary;
    private final String date;
    private final String medicine;
    private final String effectiveness;
    private final String intensity;
    private final String symptoms;
    private final String duration;

    public EventEditor(String summary, String date, String medicine, String effectiveness, String intensity, String symptoms, String duration) {

        this.summary = summary;
        this.date = date;
        this.medicine = medicine;
        this.effectiveness = effectiveness;
        this.intensity = intensity;
        this.symptoms = symptoms;
        this.duration = duration;
    }

    public Event getEvent() {
        Event event = new EventVo();

        event.setSummary(summary);

        Date startEndDate = new DateVo();
        startEndDate.setDate(date);

        event.setStart(startEndDate);
        event.setEnd(startEndDate);

        String description = String.format("MED:\"%s\";EFF:\"%s\";INT:\"%s\";SYM:\"%s\";PD:\"%s\";", medicine, effectiveness, intensity, symptoms, duration);
        event.setDescription(description);

        return event;
    }
}
