package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.AreaChart;
import com.unrealpizza.migrainetrackerv3.model.capi.ChartType;
import com.unrealpizza.migrainetrackerv3.model.capi.FetchType;
import com.unrealpizza.migrainetrackerv3.model.capi.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.model.common.Interval;
import com.unrealpizza.migrainetrackerv3.model.impl.AreaChartVo;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.springframework.stereotype.Service;

import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Service
public class AreaChartService {
    public AreaChart generateAreaChart(List<EventVo> base, FetchType type, String end, Integer timeFrameCount, TimeFrameUnit timeFrameUnit) {
        LocalDate endDate = DateHelper.parseDate(end);
        List<Interval> intervals = DateHelper.buildIntervals(endDate, timeFrameCount, timeFrameUnit);

        List<Integer> dataPoints = new ArrayList<>(intervals.size());
        List<String> labels = new ArrayList<>(intervals.size());

        intervals.forEach(interval -> computeInterval(base, type, interval, dataPoints, labels));

        return new AreaChartVo(ChartType.AREA, dataPoints, labels);
    }

    private void computeInterval(List<EventVo> base, FetchType type, Interval interval, List<Integer> dataPoints, List<String> labels) {
        List<EventVo> events = filterEventsIn(base, interval);

        int result = switch (type) {
            case MIGRAINE -> events.size();
            case DURATION -> (int) Math.round(new DurationCountService(events).countDuration());
            case MEDICINE -> new MedicineCountService(events).countMedicine();
            case MOH -> countMoh(events);
        };

        dataPoints.add(result);
        labels.add(DateHelper.formatLabel(interval.start()));
    }

    private List<EventVo> filterEventsIn(List<EventVo> base, Interval interval) {
        LocalDate start = interval.start();
        LocalDate end = interval.end();

        return base.stream()
                .filter(ev -> {
                    LocalDate date = LocalDate.parse(ev.getStart().getDate());
                    return !date.isBefore(start) && !date.isAfter(end);
                })
                .toList();
    }

    // TODO not dynamically medicines filter should filter user medicines with type painkiller or migraine-painkiller
    private int countMoh(List<EventVo> events) {
        String mohMedicines = URLDecoder.decode(
                "{medicines:\"st,at,zt-smt,mmz-trpf,et-fta\"}", StandardCharsets.UTF_8
        );
        EventFilter filter = new EventFilter(events, mohMedicines);
        return filter.filterMigraineEvents().size();
    }
}
