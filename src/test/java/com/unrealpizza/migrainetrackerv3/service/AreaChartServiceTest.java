package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.dto.DateDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.enums.FetchType;
import com.unrealpizza.migrainetrackerv3.enums.TimeFrameUnit;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AreaChartServiceTest {

    private final AreaChartService areaChartService = new AreaChartService(null);

    @Test
    void generateAreaChartSkipsEventsWithoutAUsableDate() {
        EventDto missingStart = new EventDto();
        missingStart.setSummary("Migraine");

        EventDto invalidDate = new EventDto();
        invalidDate.setSummary("Migraine");
        invalidDate.setStart(date("not-a-date"));

        EventDto counted = new EventDto();
        counted.setSummary("Migraine");
        counted.setStart(date("2024-01-02"));

        var chart = areaChartService.generateAreaChart(
                List.of(missingStart, invalidDate, counted),
                FetchType.MIGRAINE,
                null,
                LocalDate.of(2024, 1, 2),
                1,
                TimeFrameUnit.DAYS
        );

        assertEquals(List.of(1), chart.getDataPoints());
    }

    private static DateDto date(String value) {
        DateDto date = new DateDto();
        date.setDate(value);
        return date;
    }
}
