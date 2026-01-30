package com.unrealpizza.migrainetrackerv3.controller;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.service.context.UserContext;
import com.unrealpizza.migrainetrackerv3.service.impl.EventFilter;
import com.unrealpizza.migrainetrackerv3.service.impl.GoogleCalendarService;
import com.unrealpizza.migrainetrackerv3.service.impl.SessionService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.YearMonth;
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
            @CookieValue(value = "MT_session", required = false) String sessionId) {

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
        List<EventVo> events = googleCalendarService.collectEvents(userContext);
        EventFilter eventFilter;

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

            eventFilter = new EventFilter(
                    events,
                    String.format("{\"startDate\": \"%s\", \"endDate\": \"%s\", \"midas\": \"%s\"}", startDateStr, endDateStr, criteria)
            );

            List<EventVo> filteredEvents = eventFilter.filterMigraineEvents();
            int eventsCountMidasCriteria = filteredEvents.size();

            criteriaScores.add(eventsCountMidasCriteria);
        }

        return ResponseEntity.ok(criteriaScores.stream().mapToInt(Integer::intValue).sum());
    }
}
