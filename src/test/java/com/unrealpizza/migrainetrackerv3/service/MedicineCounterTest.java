package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.MedicineCounter;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.util.EventEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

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
}