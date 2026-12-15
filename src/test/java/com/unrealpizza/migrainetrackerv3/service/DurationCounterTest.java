package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.DurationCounter;
import com.unrealpizza.migrainetrackerv3.dto.DurationRequestDto;
import com.unrealpizza.migrainetrackerv3.dto.EventDto;
import com.unrealpizza.migrainetrackerv3.util.DescriptionEditor;
import com.unrealpizza.migrainetrackerv3.util.EventEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class DurationCounterTest {

    @Test
    void countDuration_descriptions_as_string() {

        // given
        List<EventDto> eventList = new ArrayList<>();
        EventEditor event0 = new EventEditor("Migraine", "2023-01-01", "at", "yes,yes", "high", "noi,lig,vom", "10h-12h");
        EventEditor event1 = new EventEditor("Migraine", "2023-01-02", "zt-smt", "yes,yes", "high", "noi,lig,nau", "10h-12h");
        EventEditor event2 = new EventEditor("Migraine", "2023-01-03", "at,zt-smt", "yes,yes", "high", "noi,lig,vom,nau", "10h-12h");
        EventEditor event3 = new EventEditor("Migraine", "2023-01-04", "st", "yes,yes", "high", "noi,lig,nau,vom", "10h-12h");

        eventList.add(event0.getEvent());
        eventList.add(event1.getEvent());
        eventList.add(event2.getEvent());
        eventList.add(event3.getEvent());

        // when
        DurationCounter durationCountService = new DurationCounter(eventList);
        double actual = durationCountService.countDuration();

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

        DurationRequestDto duration = new DurationRequestDto();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<EventDto> eventList = new ArrayList<>();
        EventDto event0 = new EventDto();
        event0.setDescription(description);
        EventDto event1 = new EventDto();
        event1.setDescription(description);

        eventList.add(event0);
        eventList.add(event1);

        // when
        DurationCounter durationCountService = new DurationCounter(eventList);
        double actual = durationCountService.countDuration();

        // then
        Assertions.assertEquals(14, actual);
    }

    @Test
    void countDuration_descriptions_as_json_with_multiple_durations() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi", "lig", "sme", "vis", "diz"};

        DurationRequestDto duration0 = new DurationRequestDto();
        duration0.setStart("10");
        duration0.setEnd("17");

        DurationRequestDto duration1 = new DurationRequestDto();
        duration1.setStart("18");
        duration1.setEnd("20");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration0);
        durations.add(duration1);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<EventDto> eventList = new ArrayList<>();
        EventDto event0 = new EventDto();
        event0.setDescription(description);
        EventDto event1 = new EventDto();
        event1.setDescription(description);

        eventList.add(event0);
        eventList.add(event1);

        // when
        DurationCounter durationCountService = new DurationCounter(eventList);
        double actual = durationCountService.countDuration();

        // then
        Assertions.assertEquals(18.0, actual);
    }

    @Test
    void countDuration_descriptions_as_json_with_precise_duration() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi", "lig", "sme", "vis", "diz"};

        DurationRequestDto duration = new DurationRequestDto();
        duration.setStart("10.5");
        duration.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<EventDto> eventList = new ArrayList<>();
        EventDto event0 = new EventDto();
        event0.setDescription(description);

        eventList.add(event0);

        // when
        DurationCounter durationCountService = new DurationCounter(eventList);
        double actual = durationCountService.countDuration();

        // then
        Assertions.assertEquals(6.5, actual);
    }
}