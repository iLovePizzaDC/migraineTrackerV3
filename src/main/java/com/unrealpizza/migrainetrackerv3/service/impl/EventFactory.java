package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.Gson;
import com.unrealpizza.migrainetrackerv3.model.capi.Date;
import com.unrealpizza.migrainetrackerv3.model.capi.Event;
import com.unrealpizza.migrainetrackerv3.model.capi.MigraineEventRequest;
import com.unrealpizza.migrainetrackerv3.model.capi.Reminders;
import com.unrealpizza.migrainetrackerv3.model.impl.DateVo;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.RemindersVo;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class EventFactory {
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final String SUMMARY = "Migraine";
    private static final String COLOR_ID = "3";
    private static final String VISIBILITY = "default";
    private static final String TRANSPARENCY = "transparent";

    private final Gson gson;

    public EventFactory() {
        this.gson = new Gson();
    }

    public Event createEvent(String startDate, MigraineEventRequest request) {
        LocalDate localDate = LocalDate.parse(startDate, FORMATTER);
        LocalDate endLocalDate = localDate.plusDays(1);
        String endDate = endLocalDate.format(FORMATTER);

        Event event = new EventVo();
        event.setSummary(SUMMARY);
        event.setColorId(COLOR_ID);
        event.setVisibility(VISIBILITY);
        event.setTransparency(TRANSPARENCY);
        event.setStart(createDateVo(startDate));
        event.setEnd(createDateVo(endDate));
        event.setDescription(gson.toJson(request));
        event.setReminders(createDefaultReminders());

        return event;
    }

    private Date createDateVo(String date) {
        Date dateVo = new DateVo();
        dateVo.setDate(date);

        return dateVo;
    }

    private Reminders createDefaultReminders() {
        Reminders reminders = new RemindersVo();
        reminders.setUseDefault(true);

        return reminders;
    }
}
