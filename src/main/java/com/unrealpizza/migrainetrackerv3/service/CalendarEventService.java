package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.DurationCounter;
import com.unrealpizza.migrainetrackerv3.domain.EventDetails;
import com.unrealpizza.migrainetrackerv3.domain.EventFilter;
import com.unrealpizza.migrainetrackerv3.domain.EventSummary;
import com.unrealpizza.migrainetrackerv3.domain.MedicineCounter;
import com.unrealpizza.migrainetrackerv3.domain.MedicineDoses;
import com.unrealpizza.migrainetrackerv3.exception.EventNotStoredException;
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
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class CalendarEventService {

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

        List<EventDto> migraineEvents = migraineEvents(events, filter);
        migraineEvents.forEach(CalendarEventService::normalizeDescription);

        return migraineEvents;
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
        LocalDate start = end.withDayOfMonth(1).minusMonths(2);
        LocalDate inclusiveEnd = end.withDayOfMonth(end.lengthOfMonth());
        List<EventDto> events = googleCalendarService.collectEvents(
                userId,
                DateHelper.startOfDay(start),
                DateHelper.startOfNextDay(inclusiveEnd)
        );

        int score = 0;
        for (EventDto event : migraineEvents(events, null)) {
            List<String> met = EventDetails.collectMidasCriteriaOfEvent(event.getDescription());
            for (String criterion : EventDetails.midasCriteria()) {
                if (met.contains(criterion)) {
                    score++;
                }
            }
        }

        return score;
    }

    public List<EventDto> prophylaxisEvents(Integer userId) {
        List<EventDto> events = new EventFilter(googleCalendarService.collectRecurringEvents(userId))
                .filterProphylaxisEvents();
        events.forEach(CalendarEventService::normalizeProphylaxisDescription);

        return events;
    }

    @Transactional
    public EventDto saveMigraineEvent(Integer userId, LocalDate date, MigraineEventRequestDto request) {
        List<EventDto> previousEvents = migraineEventsOn(userId, date);
        medicineStockService.applyTakenDifference(
                userId,
                takenByAbbreviation(previousEvents),
                request == null ? null : request.getMedicine()
        );

        EventDto saved = googleCalendarService.insertEvent(userId, request, date.toString());
        if (saved == null) {
            throw new EventNotStoredException();
        }

        normalizeDescription(saved);
        removeEvents(userId, eventIds(previousEvents), saved.getId());
        return saved;
    }

    @Transactional
    public void deleteMigraineEvent(Integer userId, LocalDate date) {
        List<EventDto> previousEvents = migraineEventsOn(userId, date);
        if (previousEvents.isEmpty()) {
            return;
        }

        medicineStockService.applyTakenDifference(userId, takenByAbbreviation(previousEvents), Map.of());
        removeEvents(userId, eventIds(previousEvents), null);
    }

    private List<EventDto> migraineEventsOn(Integer userId, LocalDate date) {
        return googleCalendarService.collectEvents(
                        userId,
                        DateHelper.startOfDay(date),
                        DateHelper.startOfNextDay(date)
                ).stream()
                .filter(event -> EventSummary.isMigraine(event.getSummary()))
                .toList();
    }

    private static List<String> eventIds(List<EventDto> events) {
        return events.stream().map(EventDto::getId).toList();
    }

    private void removeEvents(Integer userId, List<String> eventIds, String keptEventId) {
        for (String eventId : eventIds) {
            if (eventId != null && !eventId.equals(keptEventId)) {
                googleCalendarService.removeEvent(userId, eventId);
            }
        }
    }

    private static Map<String, Integer> takenByAbbreviation(List<EventDto> events) {
        Map<String, Integer> taken = new LinkedHashMap<>();
        for (EventDto event : events) {
            for (Map.Entry<String, Integer> dose : takenByAbbreviation(event).entrySet()) {
                taken.merge(dose.getKey(), dose.getValue(), Integer::sum);
            }
        }
        return taken;
    }

    private static Map<String, Integer> takenByAbbreviation(EventDto event) {
        if (event == null || event.getDescription() == null) {
            return Map.of();
        }
        if (event.getDescription() instanceof String stored && stored.isBlank()) {
            return Map.of();
        }

        Map<String, Object> details = EventDetails.canonicalDetails(event.getDescription());
        return MedicineDoses.fromStored(details.get("medicine"));
    }

    private static void normalizeDescription(EventDto event) {
        if (event != null) {
            event.setDescription(EventDetails.canonicalDetails(event.getDescription()));
        }
    }

    private static void normalizeProphylaxisDescription(EventDto event) {
        if (event == null || !(event.getDescription() instanceof String stored)) {
            return;
        }

        Map<String, Object> description = EventDetails.objectFromStoredText(stored);
        if (description != null) {
            event.setDescription(description);
        }
    }

    private List<EventDto> migraineEvents(List<EventDto> events, String filter) {
        EventFilter eventFilter = filter == null
                ? new EventFilter(events)
                : new EventFilter(events, filter);

        return eventFilter.filterMigraineEvents();
    }
}
