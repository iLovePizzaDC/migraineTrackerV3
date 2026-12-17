package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.EventDetails;
import com.unrealpizza.migrainetrackerv3.dto.DurationRequestDto;
import com.unrealpizza.migrainetrackerv3.util.DescriptionEditor;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.util.ArrayList;
import java.util.List;

class EventDetailsTest {

    @Test
    void collectDurationOfEvent_description_as_string() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,sme,vis,diz\";PD:\"10h-17h\";";

        // when
        double actual = EventDetails.collectDurationOfEvent(description);

        // then
        Assertions.assertEquals(7, actual);
    }

    @Test
    void collectDurationOfEvent_description_as_json() {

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

        // when
        double actual = EventDetails.collectDurationOfEvent(description);

        // then
        Assertions.assertEquals(7, actual);
    }

    @Test
    void collectIntensityOfEvent_as_string() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,sme,vis,diz\";PD:\"10h-17h\";";

        // when
        String actual = EventDetails.collectIntensityOfEvent(description);

        // then
        Assertions.assertEquals("high", actual);
    }

    @Test
    void collectIntensityOfEvent_as_json() {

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

        // when
        String actual = EventDetails.collectIntensityOfEvent(description);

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
        List<String> actual = EventDetails.collectSymptomsOfEvent(description);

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
        List<String> actual = EventDetails.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_string_with_none_symptom() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"none\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetails.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_string_with_empty_symptom() {

        // given
        String description = "MED:\"at\";EFF:\"yes\";INT:\"high\";SYM:\"\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetails.collectSymptomsOfEvent(description);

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

        DurationRequestDto duration = new DurationRequestDto();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("noi");

        // when
        List<String> actual = EventDetails.collectSymptomsOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectSymptomsOfEvent_as_json_with_multiple_symptoms() {

        // given
        String[] medicine = {"at"};
        String[] effectiveness = {"yes"};
        String intensity = "high";
        String[] symptoms = {"noi", "lig", "sme"};

        DurationRequestDto duration = new DurationRequestDto();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("noi");
        expected.add("lig");
        expected.add("sme");

        // when
        List<String> actual = EventDetails.collectSymptomsOfEvent(description);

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
        List<String> actual = EventDetails.collectMedicinesOfEvent(description);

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
        List<String> actual = EventDetails.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicineOfEvent_as_string_with_none_medicine() {

        // given
        String description = "MED:\"none\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,vis\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetails.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicineOfEvent_as_string_with_empty_medicine() {

        // given
        String description = "MED:\"\";EFF:\"yes\";INT:\"high\";SYM:\"noi,lig,vis\";PD:\"10h-17h\";";

        List<String> expected = new ArrayList<>();

        // when
        List<String> actual = EventDetails.collectMedicinesOfEvent(description);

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

        DurationRequestDto duration = new DurationRequestDto();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("at");

        // when
        List<String> actual = EventDetails.collectMedicinesOfEvent(description);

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

        DurationRequestDto duration = new DurationRequestDto();
        duration.setStart("10");
        duration.setEnd("17");

        List<DurationRequestDto> durations = new ArrayList<>();
        durations.add(duration);

        DescriptionEditor descriptionEditor = new DescriptionEditor(medicine, effectiveness, intensity, symptoms, durations);
        String description = descriptionEditor.getDescription();

        List<String> expected = new ArrayList<>();
        expected.add("at");
        expected.add("zt-smt");

        // when
        List<String> actual = EventDetails.collectMedicinesOfEvent(description);

        // then
        Assertions.assertEquals(expected, actual);
    }

    @Test
    void collectMedicinesOfEvent_as_counted_json() {
        String description = """
                {"medicine":{"st":3,"suma":1},"effectiveness":{"st":"yes","suma":"no"}}
                """;

        Assertions.assertEquals(List.of("st", "st", "st", "suma"), EventDetails.collectMedicinesOfEvent(description));
        Assertions.assertEquals(List.of("yes", "yes", "yes", "no"), EventDetails.collectEffectivenessOfEvent(description));
    }

    @Test
    void canonicalDescription_uses_the_same_shape_for_old_and_new_storage() {
        JsonMapper jsonMapper = JsonMapper.builder().build();
        String legacy = "MED:\"st,st,suma\";EFF:\"yes,yes,no\";INT:\"high\";SYM:\"noi,lig\";PD:\"10h-17h\";";
        String commaJson = """
                {"duration":[{"start":"10","end":"17"}],"intensity":"high","symptoms":["noi","lig"],"medicine":"st,st,suma","effectiveness":"yes,yes,no"}
                """;
        JsonNode expected = jsonMapper.readTree("""
                {
                  "duration": [{"start": "10", "end": "17"}],
                  "intensity": "high",
                  "symptoms": ["noi", "lig"],
                  "medicine": {"st": 2, "suma": 1},
                  "effectiveness": {"st": "yes", "suma": "no"}
                }
                """);

        Assertions.assertEquals(expected, jsonMapper.readTree(EventDetails.canonicalDescription(legacy)));
        Assertions.assertEquals(expected, jsonMapper.readTree(EventDetails.canonicalDescription(commaJson)));
        Assertions.assertEquals(expected, jsonMapper.readTree(EventDetails.canonicalDescription(expected.toString())));
    }
}