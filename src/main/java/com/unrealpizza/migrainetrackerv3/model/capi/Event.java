package com.unrealpizza.migrainetrackerv3.model.capi;

public interface Event {
    String getId();

    void setId(String id);

    void setSummary(String summary);

    String getSummary();

    String getDescription();

    void setDescription(String description);

    String getEventType();

    void setEventType(String eventType);

    String getVisibility();

    void setVisibility(String visibility);

    String getColorId();

    void setColorId(String colorId);

    String getTransparency();

    void setTransparency(String transparency);

    Reminders getReminders();

    void setReminders(Reminders reminders);

    Date getStart();

    void setStart(Date start);

    Date getEnd();

    void setEnd(Date end);
}
