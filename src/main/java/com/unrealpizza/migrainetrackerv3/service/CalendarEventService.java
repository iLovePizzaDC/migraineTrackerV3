package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.DurationCounter;
import com.unrealpizza.migrainetrackerv3.domain.EventDetails;
import com.unrealpizza.migrainetrackerv3.domain.EventFilter;
import com.unrealpizza.migrainetrackerv3.domain.MedicineCounter;
import com.unrealpizza.migrainetrackerv3.dto.AreaChartDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.MigraineEventRequestDto;
import com.unrealpizza.migrainetrackerv3.enums.FetchType;
import com.unrealpizza.migrainetrackerv3.enums.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class CalendarEventService {

    private static final List<String> MIDAS_CRITERIA = List.of(
            "workMissed",
            "workImpaired",
            "choresMissed",
            "choresImpaired",
            "socialMissed"
    );

    private final GoogleCalendarService googleCalendarService;
    private final AreaChartService areaChartService;
    private final MedicineStockService medicineStockService;

    public CalendarEventService(GoogleCalendarService googleCalendarService,
                                AreaChartService areaChartService,
                                MedicineStockService medicineStockService) {
        this.googleCalendarService = googleCalendarService;
        this.areaChartService = areaChartService;
        this.medicineStockService = medicineStockService;
    }

    public List<EventDto> migraineEvents(Integer userId, LocalDate dateMin, LocalDate dateMax, String filter) {
        List<EventDto> events = googleCalendarService.collectEvents(
                userId,
                DateHelper.startOfDay(dateMin),
                DateHelper.startOfNextDay(dateMax)
        );

        return migraineEvents(events, filter);
    }

    public int migraineCount(Integer userId, LocalDate dateMin, LocalDate dateMax, String filter) {
        return migraineEvents(userId, dateMin, dateMax, filter).size();
    }

    public int medicineCount(Integer userId, LocalDate dateMin, LocalDate dateMax, String filter) {
        List<EventDto> events = migraineEvents(userId, dateMin, dateMax, filter);
        MedicineCounter medicineCounter = filter == null
                ? new MedicineCounter(events)
                : new MedicineCounter(events, filter);

        return medicineCounter.countMedicine();
    }

    public double durationAmount(Integer userId, LocalDate dateMin, LocalDate dateMax, String filter) {
        return new DurationCounter(migraineEvents(userId, dateMin, dateMax, filter)).countDuration();
    }

    public AreaChartDto areaChart(
            Integer userId,
            FetchType type,
            LocalDate end,
            int timeFrameCount,
            TimeFrameUnit timeFrameUnit,
            String filter) {

        LocalDate dateMin = switch (timeFrameUnit) {
            case DAYS -> end.minusDays(timeFrameCount);
            case MONTHS -> end.minusMonths(timeFrameCount).withDayOfMonth(1);
        };
        Instant timeMax = switch (timeFrameUnit) {
            case DAYS -> DateHelper.startOfNextDay(end);
            case MONTHS -> DateHelper.startOfDay(end.plusMonths(1).withDayOfMonth(1));
        };

        List<EventDto> events = googleCalendarService.collectEvents(userId, DateHelper.startOfDay(dateMin), timeMax);

        return areaChartService.generateAreaChart(
                migraineEvents(events, filter),
                type,
                filter,
                end,
                timeFrameCount,
                timeFrameUnit
        );
    }

    public int midasScore(Integer userId, LocalDate end) {
        LocalDate start = end.minusMonths(3).withDayOfMonth(1);
        LocalDate inclusiveEnd = end.withDayOfMonth(end.lengthOfMonth());
        List<EventDto> events = googleCalendarService.collectEvents(
                userId,
                DateHelper.startOfDay(start),
                DateHelper.startOfNextDay(inclusiveEnd)
        );

        int score = 0;
        for (String criteria : MIDAS_CRITERIA) {
            score += migraineEvents(events, "{\"midas\":\"" + criteria + "\"}").size();
        }

        return score;
    }

    public List<EventDto> prophylaxisEvents(Integer userId) {
        return new EventFilter(googleCalendarService.collectRecurringEvents(userId)).filterProphylaxisEvents();
    }

    @Transactional
    public EventDto saveMigraineEvent(Integer userId, LocalDate date, MigraineEventRequestDto request) {
        EventDto previous = migraineEventOn(userId, date);
        medicineStockService.applyTakenDifference(
                userId,
                medicinesOf(previous),
                abbreviationsOf(request == null ? null : request.getMedicine())
        );

        EventDto saved = googleCalendarService.insertEvent(userId, request, date.toString());
        if (previous != null) {
            googleCalendarService.removeEvent(userId, previous.getId());
        }

        return saved;
    }

    @Transactional
    public void deleteMigraineEvent(Integer userId, LocalDate date) {
        EventDto previous = migraineEventOn(userId, date);
        if (previous == null) {
            return;
        }

        medicineStockService.applyTakenDifference(userId, medicinesOf(previous), List.of());
        googleCalendarService.removeEvent(userId, previous.getId());
    }

    private EventDto migraineEventOn(Integer userId, LocalDate date) {
        List<EventDto> existing = googleCalendarService.collectEvents(
                userId,
                DateHelper.startOfDay(date),
                DateHelper.startOfNextDay(date)
        );

        return existing.stream()
                .filter(event -> "Migraine".equals(event.getSummary()))
                .findFirst()
                .orElse(null);
    }

    private static List<String> medicinesOf(EventDto event) {
        if (event == null || event.getDescription() == null || event.getDescription().isBlank()) {
            return List.of();
        }

        return EventDetails.collectMedicinesOfEvent(event.getDescription());
    }

    private static List<String> abbreviationsOf(String medicine) {
        if (medicine == null || medicine.isBlank()) {
            return List.of();
        }

        return Arrays.asList(medicine.split(","));
    }

    private List<EventDto> migraineEvents(List<EventDto> events, String filter) {
        EventFilter eventFilter = filter == null
                ? new EventFilter(events)
                : new EventFilter(events, filter);

        return eventFilter.filterMigraineEvents();
    }
}
