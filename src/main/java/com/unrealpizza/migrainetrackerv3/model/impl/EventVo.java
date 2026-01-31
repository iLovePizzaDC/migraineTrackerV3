package com.unrealpizza.migrainetrackerv3.model.impl;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.unrealpizza.migrainetrackerv3.model.capi.Date;
import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.capi.Reminders;
import com.unrealpizza.migrainetrackerv3.model.capi.User;

import java.util.ArrayList;
import java.util.List;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class EventVo implements Event {
    private String kind;
    private String etag;
    private String id;
    private String status;
    private String htmlLink;
    private String created;
    private String updated;
    private String summary;
    private String description;
    private String visibility;
    private String colorId;
    private UserVo creator;
    private UserVo organizer;
    private String transparency;
    private String iCalUID;
    private String sequence;
    private RemindersVo reminders;
    private String eventType;
    private DateVo start;
    private DateVo end;
    private List<String> recurrence;

    @Override
    public String getKind() {
        return kind;
    }

    @Override
    public void setKind(String kind) {
        this.kind = kind;
    }

    @Override
    public String getEtag() {
        return etag;
    }

    @Override
    public void setEtag(String etag) {
        this.etag = etag;
    }

    @Override
    public String getId() {
        return id;
    }

    @Override
    public void setId(String id) {
        this.id = id;
    }

    @Override
    public String getStatus() {
        return status;
    }

    @Override
    public void setStatus(String status) {
        this.status = status;
    }

    @Override
    public String getHtmlLink() {
        return htmlLink;
    }

    @Override
    public void setHtmlLink(String htmlLink) {
        this.htmlLink = htmlLink;
    }

    @Override
    public String getCreated() {
        return created;
    }

    @Override
    public void setCreated(String created) {
        this.created = created;
    }

    @Override
    public String getUpdated() {
        return updated;
    }

    @Override
    public void setUpdated(String updated) {
        this.updated = updated;
    }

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
    public String getVisibility() {
        return visibility;
    }

    @Override
    public void setVisibility(String visibility) {
        this.visibility = visibility;
    }

    @Override
    public String getColorId() {
        return colorId;
    }

    @Override
    public void setColorId(String colorId) {
        this.colorId = colorId;
    }

    @Override
    public User getCreator() {
        return creator;
    }

    @Override
    public void setCreator(UserVo creator) {
        this.creator = creator;
    }

    @Override
    public User getOrganizer() {
        return organizer;
    }

    @Override
    public void setOrganizer(UserVo organizer) {
        this.organizer = organizer;
    }

    @Override
    public String getTransparency() {
        return transparency;
    }

    @Override
    public void setTransparency(String transparency) {
        this.transparency = transparency;
    }

    @Override
    public String getICalUID() {
        return iCalUID;
    }

    @Override
    public void setICalUID(String iCalUID) {
        this.iCalUID = iCalUID;
    }

    @Override
    public String getSequence() {
        return sequence;
    }

    @Override
    public void setSequence(String sequence) {
        this.sequence = sequence;
    }

    @Override
    public Reminders getReminders() {
        return reminders;
    }

    @Override
    public void setReminders(RemindersVo reminders) {
        this.reminders = reminders;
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
    public Date getStart() {
        return start;
    }

    @Override
    public void setStart(DateVo start) {
        this.start = start;
    }

    @Override
    public Date getEnd() {
        return end;
    }

    @Override
    public void setEnd(DateVo end) {
        this.end = end;
    }

    @Override
    public List<String> getRecurrence() {
        return recurrence;
    }

    @Override
    public void setRecurrence(List<String> recurrence) {
        this.recurrence =  new ArrayList<>(recurrence);
    }
}
