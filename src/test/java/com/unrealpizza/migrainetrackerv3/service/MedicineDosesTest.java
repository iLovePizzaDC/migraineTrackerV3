package com.unrealpizza.migrainetrackerv3.service;

import com.unrealpizza.migrainetrackerv3.domain.MedicineDoses;
import org.junit.jupiter.api.Test;

import java.util.LinkedHashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MedicineDosesTest {

    @Test
    void collectKeepsCaseAndDropsEmptyNoneAndNonPositiveCounts() {
        Map<String, Integer> doses = new LinkedHashMap<>();
        doses.put(" St ", 2);
        doses.put("st", 1);
        doses.put("none", 4);
        doses.put(" ", 1);
        doses.put("suma", 0);
        doses.put(null, 2);

        assertEquals(Map.of("St", 2, "st", 1), MedicineDoses.collect(doses));
    }

    @Test
    void collectNormalizedMergesAbbreviationsThatDifferOnlyByCase() {
        Map<String, Integer> doses = new LinkedHashMap<>();
        doses.put("IBU", 2);
        doses.put(" ibu ", 1);

        assertEquals(Map.of("ibu", 3), MedicineDoses.collectNormalized(doses));
    }

    @Test
    void fromStoredReadsOnlyNumericCounts() {
        Map<Object, Object> stored = new LinkedHashMap<>();
        stored.put("ibu", 2);
        stored.put("suma", "1");
        stored.put(1, 3);

        assertEquals(Map.of("ibu", 2), MedicineDoses.fromStored(stored));
    }
}
