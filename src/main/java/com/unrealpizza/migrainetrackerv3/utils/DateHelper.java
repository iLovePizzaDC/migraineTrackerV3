package com.unrealpizza.migrainetrackerv3.utils;

import com.unrealpizza.migrainetrackerv3.model.capi.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.model.common.Interval;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class DateHelper {
    public static String formatLabel(LocalDate date, TimeFrameUnit unit) {
        return switch (unit) {
            case DAYS -> date.format(DateTimeFormatter.ofPattern("dd/MM"));
            case MONTHS -> date.format(DateTimeFormatter.ofPattern("MM/yy"));
        };
    }

    public static List<Interval> buildIntervals(LocalDate end, int count, TimeFrameUnit unit) {
        List<Interval> list = new ArrayList<>();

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

            list.add(new Interval(intervalStart, intervalEnd));
        }

        return list;
    }
}
