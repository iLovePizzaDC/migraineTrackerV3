package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.dao.impl.MedicineConnector;
import com.unrealpizza.migrainetrackerv3.model.capi.*;
import com.unrealpizza.migrainetrackerv3.model.common.Interval;
import com.unrealpizza.migrainetrackerv3.model.impl.AreaChartVo;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AreaChartService {
    private final MedicineConnector medicineConnector;

    public AreaChartService(MedicineConnector medicineConnector) {
        this.medicineConnector = medicineConnector;
    }

    public AreaChart generateAreaChart(List<Event> base, FetchType type, String filter, LocalDate endDate, Integer timeFrameCount, TimeFrameUnit timeFrameUnit) {
        List<Interval> intervals = DateHelper.buildIntervals(endDate, timeFrameCount, timeFrameUnit);

        List<Integer> dataPoints = new ArrayList<>(intervals.size());
        List<String> labels = new ArrayList<>(intervals.size());

        intervals.forEach(interval -> computeInterval(base, type, interval, filter, dataPoints, labels, timeFrameUnit));

        return new AreaChartVo(ChartType.AREA, dataPoints, labels);
    }

    private void computeInterval(List<Event> base, FetchType type, Interval interval, String filter, List<Integer> dataPoints, List<String> labels, TimeFrameUnit timeFrameUnit) {
        List<Event> events = filterEventsIn(base, interval);

        int result = switch (type) {
            case MIGRAINE -> events.size();
            case DURATION -> (int) Math.round(new DurationCountService(events).countDuration());
            case MEDICINE -> filter == null
                ? new MedicineCountService(events).countMedicine()
                : new MedicineCountService(events, filter).countMedicine();
            case MOH -> countMoh(events);
        };

        dataPoints.add(result);
        labels.add(DateHelper.formatLabel(interval.start(), timeFrameUnit));
    }

    private List<Event> filterEventsIn(List<Event> base, Interval interval) {
        LocalDate start = interval.start();
        LocalDate end = interval.end();

        return base.stream()
                .filter(ev -> {
                    LocalDate date = LocalDate.parse(ev.getStart().getDate());
                    return !date.isBefore(start) && !date.isAfter(end);
                })
                .toList();
    }

    private int countMoh(List<Event> events) {
        List<Medicine> mohMedicines = medicineConnector.getMohMedicines();

        String medicineString = mohMedicines.stream()
                .map(Medicine::getAbbreviation)
                .collect(Collectors.joining(","));

        String filter = "{medicines:\"" + medicineString + "\"}";

        EventFilter eventFilter = new EventFilter(events, filter);
        return eventFilter.filterMigraineEvents().size();
    }
}
