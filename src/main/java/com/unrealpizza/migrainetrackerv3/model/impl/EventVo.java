package com.unrealpizza.migrainetrackerv3.model.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.unrealpizza.migrainetrackerv3.model.capi.Date;
import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.capi.Reminders;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventVo implements Event {
    private String id;
    private String summary;
    private String description;
    private String eventType;
    private String visibility;
    private String colorId;
    private String transparency;
    private Reminders reminders;
    private Date start;
    private Date end;

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) { this.id = id; }

    @Override
    public String getSummary() {
        return summary;
    }

    @Override
    public void setSummary(String summary) {
        this.summary = summary;
    }

    @Override
    public String getDescription() {
        return description;
    }

    @Override
    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String getEventType() {
        return eventType;
    }

    @Override
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    @Override
    public String getVisibility() { return visibility; }

    @Override
    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    @Override
    public String getColorId() { return colorId; }

    @Override
    public void setColorId(String colorId) {
        this.colorId = colorId;
    }

    @Override
    public String getTransparency() { return transparency; }

    @Override
    public void setTransparency(String transparency) {
        this.transparency = transparency;
    }

    @Override
    public Reminders getReminders() { return reminders; }

    @Override
    public void setReminders(Reminders reminders) {
        this.reminders = reminders;
    }

    @Override
    public Date getStart() {
        return start;
    }

    @Override
    public void setStart(Date start) {
        this.start = start;
    }

    @Override
    public Date getEnd() {
        return end;
    }

    @Override
    public void setEnd(Date end) {
        this.end = end;
    }
}
