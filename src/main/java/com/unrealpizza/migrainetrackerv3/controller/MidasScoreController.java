package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MidasScoreController {
    private final GoogleCalendarService googleCalendarService;

    public MidasScoreController(GoogleCalendarService googleCalendarService) {
        this.googleCalendarService = googleCalendarService;
    }

    @GetMapping("MidasScore")
    public ResponseEntity<?> getMedicineAmount(
            @RequestAttribute("userId") Integer userId,
            @RequestParam LocalDate end
    ) {

        List<String> midasCriterias = new ArrayList<>();
        midasCriterias.add("workMissed");
        midasCriterias.add("workImpaired");
        midasCriterias.add("choresMissed");
        midasCriterias.add("choresImpaired");
        midasCriterias.add("socialMissed");

        List<Integer> criteriaScores = new ArrayList<>();

        for(String criteria : midasCriterias) {
            LocalDate startDate = end.minusMonths(3).withDayOfMonth(1);
            LocalDate endDate = end.withDayOfMonth(end.lengthOfMonth());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
            String startDateStr = startDate.format(formatter);
            String endDateStr = endDate.format(formatter);

            ZoneId zone = ZoneId.of("Europe/Berlin");

            Instant timeMin = startDate.atStartOfDay(zone).toInstant();
            Instant timeMax = endDate.plusDays(1).atStartOfDay(zone).toInstant();

            int eventsCountMidasCriteria = googleCalendarService.countMigraineEvents(
                    userId,
                    timeMin,
                    timeMax,
                    String.format("{\"startDate\": \"%s\", \"endDate\": \"%s\", \"midas\": \"%s\"}", startDateStr, endDateStr, criteria));
            criteriaScores.add(eventsCountMidasCriteria);
        }

        return ResponseEntity.ok(criteriaScores.stream().mapToInt(Integer::intValue).sum());
    }
}