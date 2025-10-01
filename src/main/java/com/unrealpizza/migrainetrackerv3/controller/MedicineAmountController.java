package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.MedicineCountService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MedicineAmountController {
    private final GoogleCalendarService googleCalendarService;

    public MedicineAmountController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("MedicineAmount")
    public int getMedicineAmount(
            @RequestParam String accessToken,
            @RequestParam(required = false) String filter) {
        List<EventVo> events = googleCalendarService.collectEvents(accessToken);
        EventFilter eventFilter;

        if (filter == null) {
            eventFilter = new EventFilter(events);
        } else {
            String decodedFilter = URLDecoder.decode(filter, StandardCharsets.UTF_8);
            eventFilter = new EventFilter(events, decodedFilter);
        }

        List<EventVo> filteredEvents = eventFilter.filterMigraineEvents();

        MedicineCountService medicineCountService;

        medicineCountService = (filter == null)
                ? new MedicineCountService(filteredEvents)
                : new MedicineCountService(filteredEvents, filter);

        return medicineCountService.countMedicine();
    }
}
