package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;
import com.unrealpizza.migrainetrackerv3.util.DescriptionEditor;
import com.unrealpizza.migrainetrackerv3.util.EventEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class DurationCountServiceTest {

    @Test
    void countDuration_descriptions_as_string() {

        // given
        List<EventVo> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig,vom", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "noi,lig,nau", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig,vom,nau", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig,nau,vom", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        DurationCountService durationCountService = new DurationCountService(eventList);
        int actual = durationCountService.countDuration();

        // then
        Assertions.assertEquals(8, actual);
    }

    @Test
    void countDuration_descriptions_as_json() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi", "lig", "sme", "vis", "diz"};
        String startHour = "10";
        String endHour = "17";

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, startHour, endHour);
        String description = descriptionEditor.getDescription();

        List<EventVo> eventList = new ArrayList<>();
        EventVo event0 = new EventVo();
        event0.setDescription(description);
        EventVo event1 = new EventVo();
        event1.setDescription(description);

        eventList.add(event0);
        eventList.add(event1);

        // when
        DurationCountService durationCountService = new DurationCountService(eventList);
        int actual = durationCountService.countDuration();

        // then
        Assertions.assertEquals(14, actual);
    }
}