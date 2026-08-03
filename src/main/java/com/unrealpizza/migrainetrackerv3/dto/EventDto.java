package com.unrealpizza.migrainetrackerv3.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventDto {

    private String id;
    private String summary;
    private String description;
    private String eventType;
    private String visibility;
    private String colorId;
    private String transparency;
    private RemindersDto reminders;
    private String[] recurrence;
    private DateDto start;
    private DateDto end;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public String getVisibility() {
        return visibility;
    }

    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    public String getColorId() {
        return colorId;
    }

    public void setColorId(String colorId) {
        this.colorId = colorId;
    }

    public String getTransparency() {
        return transparency;
    }

    public void setTransparency(String transparency) {
        this.transparency = transparency;
    }

    public RemindersDto getReminders() {
        return reminders;
    }

    public void setReminders(RemindersDto reminders) {
        this.reminders = reminders;
    }

    public String[] getRecurrence() {
        return recurrence;
    }

    public void setRecurrence(String[] recurrence) {
        this.recurrence = recurrence;
    }

    public DateDto getStart() {
        return start;
    }

    public void setStart(DateDto start) {
        this.start = start;
    }

    public DateDto getEnd() {
        return end;
    }

    public void setEnd(DateDto end) {
        this.end = end;
    }
}
