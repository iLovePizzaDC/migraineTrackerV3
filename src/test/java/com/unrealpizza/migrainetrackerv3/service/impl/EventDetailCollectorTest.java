package com.unrealpizza.migrainetrackerv3.service.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.DurationRequest;
import com.unrealpizza.migrainetrackerv3.model.impl.DurationRequestVo;
import com.unrealpizza.migrainetrackerv3.util.DescriptionEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

class EventDetailCollectorTest {

    @Test
    void collectDurationOfEvent_description_as_string() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,sme,vis,diz\";PD:\"10h-17h\";";

        // when
        double actual = EventDetailCollector.collectDurationOfEvent(description);

        // then
        Assertions.assertEquals(7, actual);
    }

    @Test
    void collectDurationOfEvent_description_as_json() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi","lig","sme","vis","diz"};

        DurationRequest duration = new DurationRequestVo();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        // when
        double actual = EventDetailCollector.collectDurationOfEvent(description);

        // then
        Assertions.assertEquals(7, actual);
    }

    @Test
    void collectIntensityOfEvent_as_string() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,sme,vis,diz\";PD:\"10h-17h\";";

        // when
        String actual = EventDetailCollector.collectIntensityOfEvent(description);

        // then
        Assertions.assertEquals("high", actual);
    }

    @Test
    void collectIntensityOfEvent_as_json() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi","lig","sme","vis","diz"};

        DurationRequest duration = new DurationRequestVo();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        // when
        String actual = EventDetailCollector.collectIntensityOfEvent(description);

        // then
        Assertions.assertEquals("high", actual);
    }

    @Test
    void collectSymptomsOfEvent_as_string_with_one_symptom() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();
        expected.add("noi");

        // when
        List<String> actual = EventDetailCollector.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_string_with_multiple_symptoms() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,sme\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();
        expected.add("noi");
        expected.add("lig");
        expected.add("sme");

        // when
        List<String> actual = EventDetailCollector.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_string_with_none_symptom() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"none\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetailCollector.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_string_with_empty_symptom() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetailCollector.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_json_with_one_symptom() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi"};

        DurationRequest duration = new DurationRequestVo();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("noi");

        // when
        List<String> actual = EventDetailCollector.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_json_with_multiple_symptoms() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi","lig","sme"};

        DurationRequest duration = new DurationRequestVo();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("noi");
        expected.add("lig");
        expected.add("sme");

        // when
        List<String> actual = EventDetailCollector.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicinesOfEvent_as_string_with_one_medicine() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();
        expected.add("at");

        // when
        List<String> actual = EventDetailCollector.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicinesOfEvent_as_string_with_multiple_medicine() {

        // given
        String description = "MED:\"at,zt-smt\";EFF:\"yes\";INT:\"high\";SYM:\"noi\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();
        expected.add("at");
        expected.add("zt-smt");

        // when
        List<String> actual = EventDetailCollector.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicineOfEvent_as_string_with_none_medicine() {

        // given
        String description = "MED:\"none\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,vis\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetailCollector.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicineOfEvent_as_string_with_empty_medicine() {

        // given
        String description = "MED:\"\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,vis\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetailCollector.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicinesOfEvent_as_json_with_one_medicine() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi"};

        DurationRequest duration = new DurationRequestVo();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("at");

        // when
        List<String> actual = EventDetailCollector.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicinesOfEvent_as_json_with_multiple_medicine() {

        // given
        String[] medicine = {"at", "zt-smt"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi"};

        DurationRequest duration = new DurationRequestVo();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequest> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("at");
        expected.add("zt-smt");

        // when
        List<String> actual = EventDetailCollector.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }
}