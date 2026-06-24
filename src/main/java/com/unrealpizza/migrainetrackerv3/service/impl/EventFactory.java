package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dto.DateDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.dto.RemindersDto;
import org.springframework.stereotype.Service;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;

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

    private final JsonMapper jsonMapper;

    public EventFactory(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    public EventDto createEvent(String startDate, MigraineEventRequestDto request) {
        LocalDate localDate = LocalDate.parse(startDate, FORMATTER);
        String endDate = localDate.plusDays(1).format(FORMATTER);

        EventDto event = new EventDto();
        event.setSummary(SUMMARY);
        event.setColorId(COLOR_ID);
        event.setVisibility(VISIBILITY);
        event.setTransparency(TRANSPARENCY);
        event.setStart(createDateVo(startDate));
        event.setEnd(createDateVo(endDate));

        try {
            event.setDescription(jsonMapper.writeValueAsString(request));
        } catch (JacksonException e) {
            throw new RuntimeException("Could not serialize request", e);
        }

        event.setReminders(createDefaultReminders());

        return event;
    }

    private DateDto createDateVo(String date) {
        DateDto dateVo = new DateDto();
        dateVo.setDate(date);

        return dateVo;
    }

    private RemindersDto createDefaultReminders() {
        RemindersDto reminders = new RemindersDto();
        reminders.setUseDefault(true);

        return reminders;
    }
}