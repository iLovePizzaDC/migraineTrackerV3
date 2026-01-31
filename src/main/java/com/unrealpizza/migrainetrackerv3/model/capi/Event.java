package com.unrealpizza.migrainetrackerv3.model.capi;

import com.unrealpizza.migrainetrackerv3.model.impl.DateVo;
import com.unrealpizza.migrainetrackerv3.model.impl.RemindersVo;
import com.unrealpizza.migrainetrackerv3.model.impl.UserVo;

import java.util.List;

// TODO update vo and remove unused and null fields
public interface Event {
    String getKind();

    void setKind(String kind);

    String getEtag();

    void setEtag(String etag);

    String getId();

    void setId(String id);

    String getStatus();

    void setStatus(String status);

    String getHtmlLink();

    void setHtmlLink(String htmlLink);

    String getCreated();

    void setCreated(String created);

    String getUpdated();

    void setUpdated(String updated);

    String getSummary();

    void setSummary(String summary);

    String getDescription();

    void setDescription(String description);

    String getVisibility();

    void setVisibility(String visibility);

    String getColorId();

    void setColorId(String colorId);

    User getCreator();

    void setCreator(UserVo creator);

    User getOrganizer();

    void setOrganizer(UserVo organizer);

    String getTransparency();

    void setTransparency(String transparency);

    String getICalUID();

    void setICalUID(String iCalUID);

    String getSequence();

    void setSequence(String sequence);

    Reminders getReminders();

    void setReminders(RemindersVo reminders);

    String getEventType();

    void setEventType(String eventType);

    Date getStart();

    void setStart(DateVo start);

    Date getEnd();

    void setEnd(DateVo end);

    List<String> getRecurrence();

    void setRecurrence(List<String> recurrence);
}
