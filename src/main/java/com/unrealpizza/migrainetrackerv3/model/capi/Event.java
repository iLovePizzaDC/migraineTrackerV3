package com.unrealpizza.migrainetrackerv3.model.capi;

import com.unrealpizza.migrainetrackerv3.model.impl.DateVo;
import com.unrealpizza.migrainetrackerv3.model.impl.RemindersVo;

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

    RemindersVo getReminders();

    void setReminders(RemindersVo reminders);

    Date getStart();

    void setStart(DateVo start);

    Date getEnd();

    void setEnd(DateVo end);
}
