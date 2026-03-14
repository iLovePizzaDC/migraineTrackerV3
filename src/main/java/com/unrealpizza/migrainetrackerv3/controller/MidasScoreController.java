package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@RestController
@RequestMapping("/api")
public class MidasScoreController {
    private final GoogleCalendarService googleCalendarService;
    private final SessionService sessionService;

    public MidasScoreController(GoogleCalendarService googleCalendarService, SessionService sessionService) {
        this.googleCalendarService = googleCalendarService;
        this.sessionService = sessionService;
    }

    @GetMapping("MidasScore")
    public ResponseEntity<?> getMedicineAmount(
            @CookieValue(value = "MT_session", required = false) String sessionId,
            @RequestParam LocalDate end
    ) {

        if (sessionId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        SessionService.SessionData session = sessionService.get(sessionId);

        if (session == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        Integer userId = session.userId();
        String accessToken = session.accessToken();
        UserContext userContext = new UserContext(userId, accessToken);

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

            Instant timeMin = startDate.atStartOfDay(ZoneOffset.UTC).toInstant();
            Instant timeMax = endDate.plusDays(1).atStartOfDay(ZoneOffset.UTC).toInstant();

            int eventsCountMidasCriteria = googleCalendarService.countMigraineEvents(
                    userContext,
                    timeMin,
                    timeMax,
                    String.format("{\"startDate\": \"%s\", \"endDate\": \"%s\", \"midas\": \"%s\"}", startDateStr, endDateStr, criteria));
            criteriaScores.add(eventsCountMidasCriteria);
        }

        return ResponseEntity.ok(criteriaScores.stream().mapToInt(Integer::intValue).sum());
    }
}
