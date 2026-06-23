package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.MedicineCountService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MedicineAmountController {
    private final GoogleCalendarService googleCalendarService;

    public MedicineAmountController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("MedicineAmount")
    public ResponseEntity<?> getMedicineAmount(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate dateMin,
            @RequestParam LocalDate dateMax,
            @RequestParam(required = false) String filter) {

        ZoneId zone = ZoneId.of("Europe/Berlin");

        Instant timeMin = dateMin.atStartOfDay(zone).toInstant();
        Instant timeMax = dateMax.plusDays(1).atStartOfDay(zone).toInstant();

        List<EventDto> events = googleCalendarService.collectEvents(userId, timeMin, timeMax);
        EventFilter eventFilter;

        if (filter == null) {
            eventFilter = new EventFilter(events);
        } else {
            String decodedFilter = URLDecoder.decode(filter, StandardCharsets.UTF_8);
            eventFilter = new EventFilter(events, decodedFilter);
        }

        List<EventDto> filteredEvents = eventFilter.filterMigraineEvents();

        MedicineCountService medicineCountService;

        medicineCountService = (filter == null)
                ? new MedicineCountService(filteredEvents)
                : new MedicineCountService(filteredEvents, filter);

        return ResponseEntity.ok(medicineCountService.countMedicine());
    }
}