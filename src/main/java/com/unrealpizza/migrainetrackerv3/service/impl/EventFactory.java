package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.Gson;
import com.unrealpizza.migrainetrackerv3.model.impl.DateVo;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MigraineEventRequestVo;
import com.unrealpizza.migrainetrackerv3.model.impl.RemindersVo;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

@Service
public class EventFactory {
    private static final String DATE_PATTERN = "yyyy-MM-dd";
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern(DATE_PATTERN);
    private static final String TIME_ZONE = "Europe/Berlin";
    private static final String SUMMARY = "Migraine";
    private static final String COLOR_ID = "3";
    private static final String VISIBILITY = "default";
    private static final String TRANSPARENCY = "transparent";

    private final Gson gson;

    public EventFactory() {
        this.gson = new Gson();
    }

    public EventVo createEvent(String startDate, MigraineEventRequestVo request) {
        LocalDate localDate = LocalDate.parse(startDate, FORMATTER);
        LocalDate endLocalDate = localDate.plusDays(1);
        String endDate = endLocalDate.format(FORMATTER);

        EventVo event = new EventVo();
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

    private DateVo createDateVo(String date) {
        DateVo dateVo = new DateVo();
        dateVo.setDate(date);
        dateVo.setTimeZone(TIME_ZONE);

        return dateVo;
    }

    private RemindersVo createDefaultReminders() {
        RemindersVo reminders = new RemindersVo();
        reminders.setUseDefault(true);

        return reminders;
    }
}
