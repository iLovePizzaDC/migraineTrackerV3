package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.DurationCounter;
import com.unrealpizza.migrainetrackerv3.domain.EventFilter;
import com.unrealpizza.migrainetrackerv3.domain.MedicineCounter;
import com.unrealpizza.migrainetrackerv3.repository.MedicineRepository;
import com.unrealpizza.migrainetrackerv3.dto.AreaChartDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.dto.IntervalDto;
import com.unrealpizza.migrainetrackerv3.dto.MedicineDto;
import com.unrealpizza.migrainetrackerv3.enums.ChartType;
import com.unrealpizza.migrainetrackerv3.enums.FetchType;
import com.unrealpizza.migrainetrackerv3.enums.TimeFrameUnit;
import com.unrealpizza.migrainetrackerv3.utils.DateHelper;
import org.springframework.stereotype.Service;
import tools.jackson.databind.json.JsonMapper;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class AreaChartService {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    private final MedicineRepository medicineRepository;

    public AreaChartService(MedicineRepository medicineRepository) {
        this.medicineRepository = medicineRepository;
    }

    public AreaChartDto generateAreaChart(List<EventDto> base, FetchType type, String filter, LocalDate endDate, Integer timeFrameCount, TimeFrameUnit timeFrameUnit) {
        List<IntervalDto> intervals = DateHelper.buildIntervals(endDate, timeFrameCount, timeFrameUnit);

        List<Integer> dataPoints = new ArrayList<>(intervals.size());
        List<String> labels = new ArrayList<>(intervals.size());

        intervals.forEach(interval -> computeInterval(base, type, interval, filter, dataPoints, labels, timeFrameUnit));

        return new AreaChartDto(ChartType.AREA, dataPoints, labels);
    }

    private void computeInterval(List<EventDto> base, FetchType type, IntervalDto interval, String filter, List<Integer> dataPoints, List<String> labels, TimeFrameUnit timeFrameUnit) {
        List<EventDto> events = filterEventsIn(base, interval);

        int result = switch (type) {
            case MIGRAINE -> events.size();
            case DURATION -> (int) Math.round(new DurationCounter(events).countDuration());
            case MEDICINE -> filter == null
                    ? new MedicineCounter(events).countMedicine()
                    : new MedicineCounter(events, filter).countMedicine();
            case MOH -> countMoh(events);
        };

        dataPoints.add(result);
        labels.add(DateHelper.formatLabel(interval.start(), timeFrameUnit));
    }

    private List<EventDto> filterEventsIn(List<EventDto> base, IntervalDto interval) {
        LocalDate start = interval.start();
        LocalDate end = interval.end();

        return base.stream()
                .filter(event -> {
                    if (event.getStart() == null || event.getStart().getDate() == null) {
                        return false;
                    }
                    try {
                        LocalDate date = LocalDate.parse(event.getStart().getDate());
                        return !date.isBefore(start) && !date.isAfter(end);
                    } catch (DateTimeParseException ex) {
                        return false;
                    }
                })
                .toList();
    }

    private int countMoh(List<EventDto> events) {
        List<MedicineDto> mohMedicines = medicineRepository.getMohMedicines();

        String medicineString = mohMedicines.stream()
                .map(MedicineDto::getAbbreviation)
                .collect(Collectors.joining(","));

        Map<String, String> filterMap = new LinkedHashMap<>();
        filterMap.put("medicines", medicineString);
        String filter = JSON_MAPPER.writeValueAsString(filterMap);

        EventFilter eventFilter = new EventFilter(events, filter);
        return eventFilter.filterMigraineEvents().size();
    }
}