package com.unrealpizza.migrainetrackerv3.utils;

import com.unrealpizza.migrainetrackerv3.dto.IntervalDto;
import com.unrealpizza.migrainetrackerv3.enums.TimeFrameUnit;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DateHelper {

    public static final ZoneId ZONE = ZoneId.of("Europe/Berlin");

    private DateHelper() {
    }

    public static Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(ZONE).toInstant();
    }

    public static Instant startOfNextDay(LocalDate date) {
        return date.plusDays(1).atStartOfDay(ZONE).toInstant();
    }

    public static String formatLabel(LocalDate date, TimeFrameUnit unit) {

        return switch (unit) {
            case DAYS -> date.format(DateTimeFormatter.ofPattern("dd/MM"));
            case MONTHS -> date.format(DateTimeFormatter.ofPattern("MM/yy"));
        };
    }

    public static List<IntervalDto> buildIntervals(LocalDate end, int count, TimeFrameUnit unit) {
        List<IntervalDto> list = new ArrayList<>();

        for (int index = 0; index < count; index++) {
            LocalDate intervalStart;
            LocalDate intervalEnd;

            if (unit == TimeFrameUnit.MONTHS) {
                LocalDate month = end.minusMonths(count - 1 - index).withDayOfMonth(1);
                intervalStart = month;
                intervalEnd = month.withDayOfMonth(month.lengthOfMonth());
            } else {
                intervalStart = end.minusDays(count - 1 - index);
                intervalEnd = intervalStart;
            }

            list.add(new IntervalDto(intervalStart, intervalEnd));
        }

        return list;
    }
}
