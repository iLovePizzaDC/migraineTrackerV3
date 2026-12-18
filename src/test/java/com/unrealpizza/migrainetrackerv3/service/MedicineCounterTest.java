package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.MedicineCounter;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.util.EventEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

class MedicineCounterTest {

    @Test
    void countMedicine_with_effectiveness() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at,zt-smt", "yes,no", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "no,no", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        MedicineCounter medicineCountService = new MedicineCounter(eventList, "{}");
        int actual = medicineCountService.countMedicine();

        // then
        Assertions.assertEquals(6, actual);
    }

    @Test
    void countMedicine_with_yes_effectiveness_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at,zt-smt,st", "yes,no,no", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "no,no", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        MedicineCounter medicineCountService = new MedicineCounter(eventList, "{\"effectiveness\":{\"zt-smt\":\"yes\",\"at\":\"yes\"}}");
        int actual = medicineCountService.countMedicine();

        // then
        Assertions.assertEquals(3, actual);
    }

    @Test
    void countMedicine_with_no_effectiveness_filter() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at,zt-smt,st", "yes,no,no", "high", "noi,lig", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "no,no", "high", "noi,lig", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());

        // when
        MedicineCounter medicineCountService = new MedicineCounter(eventList, "{\"effectiveness\":{\"zt-smt\":\"no\",\"at\":\"yes\"}}");
        int actual = medicineCountService.countMedicine();

        // then
        Assertions.assertEquals(4, actual);
    }

    @Test
    void countMedicine_without_effectiveness_counts_every_dose() {
        EventDto event = new EventDto();
        event.setDescription("{\"medicine\":{\"st\":2}}");

        int actual = new MedicineCounter(List.of(event)).countMedicine();

        Assertions.assertEquals(2, actual);
    }

    @Test
    void countMedicine_with_plain_yes_filter_counts_effective_doses() {
        List<EventDto> eventList = new ArrayList<>();
        eventList.add(new EventEditor("Migraine", "2023-01-01", "at,zt-smt", "yes,no", "high", "noi,lig", "10h-12h").getEvent());
        eventList.add(new EventEditor("Migraine", "2023-01-02", "at,zt-smt", "no,no", "high", "noi,lig", "10h-12h").getEvent());
        eventList.add(new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig", "10h-12h").getEvent());

        int actual = new MedicineCounter(eventList, "{\"effectiveness\":\"yes\"}").countMedicine();

        Assertions.assertEquals(3, actual);
    }

    @Test
    void countMedicine_counts_a_partial_effectiveness_number() {
        EventDto event = new EventDto();
        event.setDescription(Map.of(
                "medicine", Map.of("st", 2),
                "effectiveness", Map.of("st", 1)
        ));

        Assertions.assertEquals(1, new MedicineCounter(List.of(event), "{\"effectiveness\":\"yes\"}").countMedicine());
        Assertions.assertEquals(1, new MedicineCounter(List.of(event), "{\"effectiveness\":\"no\"}").countMedicine());
        Assertions.assertEquals(2, new MedicineCounter(List.of(event), "{}").countMedicine());
    }
}