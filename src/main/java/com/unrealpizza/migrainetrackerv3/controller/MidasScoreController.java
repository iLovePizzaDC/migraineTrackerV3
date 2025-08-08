package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilterService;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
public class MidasScoreController {

    @GetMapping("MidasScore")
    public int getMedicineAmount(
            @RequestParam String accessToken) {

        List<EventVo> events = GoogleCalendarService.collectEvents(accessToken);
        EventFilterService eventFilterService;

        List<String> midasCriterias = new ArrayList<>();
        midasCriterias.add("workMissed");
        midasCriterias.add("workImpaired");
        midasCriterias.add("choresMissed");
        midasCriterias.add("choresImpaired");
        midasCriterias.add("socialMissed");

        List<Integer> criteriaScores = new ArrayList<>();

        for(String criteria : midasCriterias) {

            LocalDate today = LocalDate.now();
            YearMonth currentMonth = YearMonth.from(today);

            LocalDate startDate = currentMonth.minusMonths(3).atDay(1);
            LocalDate endDate = currentMonth.minusMonths(1).atEndOfMonth();

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String startDateStr = startDate.format(formatter);
            String endDateStr = endDate.format(formatter);

            eventFilterService = new EventFilterService(
                    events,
                    String.format("{\"startDate\": \"%s\", \"endDate\": \"%s\", \"midas\": \"%s\"}", startDateStr, endDateStr, criteria)
            );

            List<EventVo> filteredEvents = eventFilterService.filterMigraineEvents();
            int eventsCountMidasCriteria = filteredEvents.size();

            criteriaScores.add(eventsCountMidasCriteria);
        }

        return criteriaScores.stream().mapToInt(Integer::intValue).sum();
    }
}
