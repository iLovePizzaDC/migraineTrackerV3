package com.unrealpizza.migrainetrackerv3.domain;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class EventDetails {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();
    private static final List<String> MIDAS_FIELDS = List.of(
            "workMissed",
            "workImpaired",
            "choresMissed",
            "choresImpaired",
            "socialMissed"
    );

    public static Map<String, Object> canonicalDetails(Object description) {
        Map<String, Object> canonical = new LinkedHashMap<>();
        JsonNode parsedDescription = detailsOf(description);

        List<Map<String, String>> duration = parsedDescription != null
                ? durationsFromJson(parsedDescription.get("duration"))
                : durationsFromLegacy(storedText(description));
        putWhenPresent(canonical, "duration", duration);

        String intensity = collectIntensityOfEvent(description);
        if (intensity != null && !intensity.isBlank()) {
            canonical.put("intensity", intensity);
        }

        List<String> symptoms = hasText(description) ? collectSymptomsOfEvent(description) : List.of();
        putWhenPresent(canonical, "symptoms", symptoms);
        putTakenMedicine(canonical, description, parsedDescription);

        if (parsedDescription != null) {
            Map<String, Boolean> midas = midasFrom(parsedDescription.get("midas"));
            putWhenPresent(canonical, "midas", midas);
        }

        return canonical;
    }

    public static double collectDurationOfEvent(Object description) {
        double duration = 0;

        JsonNode eventDetail = detailsOf(description);
        if (eventDetail != null) {
            JsonNode durationsElement = eventDetail.get("duration");

            if (durationsElement != null && durationsElement.isArray()) {
                duration = processDurationsElement(durationsElement);
            }
        } else {
            String stored = storedText(description);
            if (stored != null) {
                duration = calculateDeprecatedDurations(stored);
            }
        }

        return duration;
    }

    public static String collectIntensityOfEvent(Object description) {
        String intensity;

        JsonNode eventDetail = detailsOf(description);
        if (eventDetail != null) {
            JsonNode intensityNode = eventDetail.get("intensity");
            intensity = intensityNode == null || intensityNode.isNull() ? null : intensityNode.asString();
        } else if (hasText(storedText(description))) {
            Map<String, String> detail = generateEventDetailMap(storedText(description));
            String legacyIntensity = detail.get("INT");
            intensity = legacyIntensity == null ? null : legacyIntensity.replace("\"", "");
        } else {
            intensity = null;
        }

        return intensity;
    }

    public static List<String> collectSymptomsOfEvent(Object description) {
        List<String> symptoms = new ArrayList<>();

        JsonNode eventDetail = detailsOf(description);
        if (eventDetail != null) {
            JsonNode eventSymptomsElement = eventDetail.get("symptoms");

            if (eventSymptomsElement == null || eventSymptomsElement.isNull()) {
                return symptoms;
            } else if (eventSymptomsElement.isArray()) {
                for (JsonNode element : eventSymptomsElement) {
                    symptoms.add(element.asString());
                }
            } else if (eventSymptomsElement.isValueNode()) {
                addItemToList(symptoms, eventSymptomsElement.asString());
            }
        } else if (hasText(storedText(description))) {
            Map<String, String> detail = generateEventDetailMap(storedText(description));
            String eventSymptomsString = detail.get("SYM");
            addItemToList(symptoms, eventSymptomsString);
        }

        return symptoms;
    }

    public static List<String> collectMedicinesOfEvent(Object description) {
        List<String> medicines = new ArrayList<>();

        JsonNode eventDetail = detailsOf(description);
        if (eventDetail != null) {
            JsonNode eventMedicineElement = eventDetail.get("medicine");

            if (eventMedicineElement == null || eventMedicineElement.isNull()) {
                return medicines;
            } else if (eventMedicineElement.isObject()) {
                appendCountedValues(medicines, eventMedicineElement, null);
            } else if (eventMedicineElement.isArray()) {
                for (JsonNode medicineElement : eventMedicineElement) {
                    addItemToList(medicines, medicineElement.asString());
                }
            } else if (eventMedicineElement.isValueNode()) {
                addItemToList(medicines, eventMedicineElement.asString());
            }
        } else if (hasText(storedText(description))) {
            Map<String, String> detail = generateEventDetailMap(storedText(description));
            String eventMedicineString = detail.get("MED");
            addItemToList(medicines, eventMedicineString);
        }

        return medicines;
    }

    public static List<String> collectEffectivenessOfEvent(Object description) {
        List<String> effectiveness = new ArrayList<>();

        JsonNode eventDetail = detailsOf(description);
        if (eventDetail != null) {
            JsonNode eventEffectivenessElement = eventDetail.get("effectiveness");

            if (eventEffectivenessElement == null || eventEffectivenessElement.isNull()) {
                return effectiveness;
            } else if (eventEffectivenessElement.isObject()) {
                JsonNode medicines = eventDetail.get("medicine");
                if (medicines != null && medicines.isObject()) {
                    appendCountedValues(effectiveness, medicines, eventEffectivenessElement);
                } else {
                    for (Map.Entry<String, JsonNode> entry : eventEffectivenessElement.properties()) {
                        addItemToList(effectiveness, entry.getValue().asString());
                    }
                }
            } else if (eventEffectivenessElement.isArray()) {
                for (JsonNode effectivenessElement : eventEffectivenessElement) {
                    addItemToList(effectiveness, effectivenessElement.asString());
                }
            } else if (eventEffectivenessElement.isValueNode()) {
                addItemToList(effectiveness, eventEffectivenessElement.asString());
            }
        } else if (hasText(storedText(description))) {
            Map<String, String> detail = generateEventDetailMap(storedText(description));
            String eventEffectivenessString = detail.get("EFF");
            addItemToList(effectiveness, eventEffectivenessString);
        }

        return effectiveness;
    }

    public static List<String> collectMidasCriteriaOfEvent(Object description) {
        List<String> midasCriteria = new ArrayList<>();

        JsonNode eventDetail = detailsOf(description);
        if (eventDetail != null) {
            JsonNode eventMidasElement = eventDetail.get("midas");

            if (eventMidasElement != null && eventMidasElement.isObject()) {
                for (Map.Entry<String, JsonNode> entry : eventMidasElement.properties()) {
                    String key = entry.getKey();
                    JsonNode value = entry.getValue();

                    if (value.isBoolean() && value.asBoolean()) {
                        addItemToList(midasCriteria, key);
                    }
                }
            }
        }

        return midasCriteria;
    }

    public static Map<String, Object> objectFromStoredText(String description) {
        JsonNode stored = parseAsJsonObjectOrNull(description);
        if (stored == null) {
            return null;
        }

        Map<String, Object> details = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> field : stored.properties()) {
            details.put(field.getKey(), storedValue(field.getValue()));
        }
        return details;
    }

    private static Object storedValue(JsonNode value) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isBoolean()) {
            return value.asBoolean();
        }
        if (value.isIntegralNumber()) {
            return value.intValue();
        }
        if (value.isNumber()) {
            return value.numberValue();
        }
        if (value.isString()) {
            return value.asString();
        }
        return JSON_MAPPER.treeToValue(value, Object.class);
    }

    private static JsonNode detailsOf(Object description) {
        if (description instanceof JsonNode node) {
            return node.isObject() ? node : null;
        }
        if (description instanceof Map<?, ?>) {
            JsonNode node = JSON_MAPPER.valueToTree(description);
            return node.isObject() ? node : null;
        }
        if (description instanceof String stored) {
            return parseAsJsonObjectOrNull(stored);
        }
        return null;
    }

    private static String storedText(Object description) {
        return description instanceof String stored ? stored : null;
    }

    private static JsonNode parseAsJsonObjectOrNull(String json) {
        try {
            JsonNode node = JSON_MAPPER.readTree(json);
            return node.isObject() ? node : null;
        } catch (Exception e) {
            return null;
        }
    }

    private static double processDurationsElement(JsonNode durationsArray) {
        double duration = 0;

        for (JsonNode durationElement : durationsArray) {
            duration += calculateDuration(durationElement);
        }

        return duration;
    }

    private static double calculateDeprecatedDurations(String description) {
        Map<String, String> eventDetail = generateEventDetailMap(description);
        String eventDuration = eventDetail.get("PD");
        if (eventDuration == null || eventDuration.isBlank()) {
            return 0;
        }
        eventDuration = eventDuration.replace("h", "");

        String[] splitEventDuration = eventDuration.split(",");
        double sumHours = 0;
        for (String currentDuration : splitEventDuration) {
            if (!currentDuration.toLowerCase().contains("none")) {
                sumHours += (int) parseDuration(currentDuration);
            }
        }

        return sumHours;
    }

    private static Map<String, String> generateEventDetailMap(String eventDescription) {
        String[] eventDetail = eventDescription.split(";");
        Map<String, String> eventDetailMap = new HashMap<>();

        for (String pair : eventDetail) {
            String[] keyValue = pair.split(":");

            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim().replace("\"", "");
                eventDetailMap.put(key, value);
            }
        }

        return eventDetailMap;
    }

    private static void appendCountedValues(List<String> values, JsonNode counts, JsonNode labels) {
        for (Map.Entry<String, JsonNode> entry : counts.properties()) {
            String abbreviation = entry.getKey();
            int doseCount = countOf(entry.getValue());
            if (abbreviation == null || abbreviation.isBlank() || abbreviation.equalsIgnoreCase("none") || doseCount <= 0) {
                continue;
            }

            String repeatedValue = abbreviation;
            if (labels != null) {
                JsonNode label = labels.get(abbreviation);
                repeatedValue = label == null || label.isNull() ? "" : label.asString();
            }

            values.addAll(Collections.nCopies(doseCount, repeatedValue));
        }
    }

    private static int countOf(JsonNode value) {
        if (value == null || value.isNull()) {
            return 0;
        }
        if (value.isNumber()) {
            return value.intValue();
        }
        if (value.isString()) {
            try {
                return Integer.parseInt(value.asString());
            } catch (NumberFormatException ex) {
                return 0;
            }
        }

        return 0;
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private static boolean hasText(Object description) {
        if (description instanceof String stored) {
            return hasText(stored);
        }
        if (description instanceof Map<?, ?> details) {
            return !details.isEmpty();
        }
        return description != null;
    }

    private static void putTakenMedicine(Map<String, Object> canonical, Object description, JsonNode parsedDescription) {
        JsonNode medicineNode = parsedDescription == null ? null : parsedDescription.get("medicine");
        JsonNode effectivenessNode = parsedDescription == null ? null : parsedDescription.get("effectiveness");
        boolean storedAsCounts = medicineNode != null
                && medicineNode.isObject()
                && (effectivenessNode == null || effectivenessNode.isNull() || effectivenessNode.isObject());

        Map<String, Integer> medicine;
        Map<String, Integer> effectiveness;
        if (storedAsCounts) {
            medicine = medicineCounts(medicineNode);
            effectiveness = effectivenessAlongside(effectivenessNode, medicine);
        } else if (hasText(description)) {
            DoseCounts listed = countListedDoses(
                    collectMedicinesOfEvent(description),
                    collectEffectivenessOfEvent(description)
            );
            medicine = listed.medicine();
            effectiveness = listed.effectiveness();
        } else {
            return;
        }

        putWhenPresent(canonical, "medicine", medicine);
        putWhenPresent(canonical, "effectiveness", effectiveness);
    }

    private static Map<String, Integer> medicineCounts(JsonNode medicine) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        for (Map.Entry<String, JsonNode> entry : medicine.properties()) {
            String abbreviation = entry.getKey() == null ? "" : entry.getKey().trim();
            int doseCount = countOf(entry.getValue());
            if (abbreviation.isEmpty() || abbreviation.equalsIgnoreCase("none") || doseCount <= 0) {
                continue;
            }
            counts.merge(abbreviation, doseCount, Integer::sum);
        }
        return counts;
    }

    private static Map<String, Integer> effectivenessAlongside(JsonNode effectiveness, Map<String, Integer> medicine) {
        Map<String, Integer> counts = new LinkedHashMap<>();
        if (effectiveness == null || !effectiveness.isObject()) {
            return counts;
        }

        for (String abbreviation : medicine.keySet()) {
            Integer count = effectivenessCount(effectiveness.get(abbreviation), medicine.get(abbreviation));
            if (count != null) {
                counts.put(abbreviation, count);
            }
        }
        return counts;
    }

    private static Integer effectivenessCount(JsonNode value, int taken) {
        if (value == null || value.isNull()) {
            return null;
        }
        if (value.isNumber()) {
            return Math.clamp(value.intValue(), 0, taken);
        }
        return effectivenessCount(value.asString(), taken);
    }

    private static DoseCounts countListedDoses(List<String> medicines, List<String> effectivenessLabels) {
        DoseCounts counts = new DoseCounts();
        Iterator<String> labels = effectivenessLabels.iterator();
        for (String rawName : medicines) {
            String abbreviation = rawName == null ? "" : rawName.trim();
            boolean countedDose = !abbreviation.isEmpty() && !abbreviation.equalsIgnoreCase("none");
            if (countedDose) {
                counts.medicine().merge(abbreviation, 1, Integer::sum);
            }
            if (!labels.hasNext()) {
                continue;
            }
            if (!countedDose) {
                labels.next();
                continue;
            }
            Integer effectiveDoses = effectivenessCount(labels.next(), 1);
            if (effectiveDoses != null) {
                counts.effectiveness().merge(abbreviation, effectiveDoses, Integer::sum);
            }
        }
        return counts;
    }

    private record DoseCounts(Map<String, Integer> medicine, Map<String, Integer> effectiveness) {
        private DoseCounts() {
            this(new LinkedHashMap<>(), new LinkedHashMap<>());
        }
    }

    private static Integer effectivenessCount(String raw, int taken) {
        if (raw == null) {
            return null;
        }
        String value = raw.trim();
        if (value.isEmpty() || value.equalsIgnoreCase("none")) {
            return null;
        }
        if (value.equalsIgnoreCase("yes")) {
            return taken;
        }
        if (value.equalsIgnoreCase("no")) {
            return 0;
        }
        try {
            int parsed = Integer.parseInt(value);
            int capped = taken > 0 ? Math.min(parsed, taken) : parsed;
            return Math.max(0, capped);
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private static void putWhenPresent(Map<String, Object> description, String field, Map<?, ?> value) {
        if (value != null && !value.isEmpty()) {
            description.put(field, value);
        }
    }

    private static void putWhenPresent(Map<String, Object> description, String field, List<?> value) {
        if (value != null && !value.isEmpty()) {
            description.put(field, value);
        }
    }

    private static List<Map<String, String>> durationsFromJson(JsonNode durations) {
        List<Map<String, String>> ranges = new ArrayList<>();
        if (durations == null || !durations.isArray()) {
            return ranges;
        }

        for (JsonNode duration : durations) {
            if (duration == null || !duration.isObject()) {
                continue;
            }
            String start = nodeText(duration.get("start"));
            String end = nodeText(duration.get("end"));
            if (start == null || end == null) {
                continue;
            }
            ranges.add(durationRange(start, end));
        }

        return ranges;
    }

    private static List<Map<String, String>> durationsFromLegacy(String description) {
        List<Map<String, String>> ranges = new ArrayList<>();
        if (description == null || description.isBlank()) {
            return ranges;
        }

        String periodText = generateEventDetailMap(description).get("PD");
        if (periodText == null || periodText.isBlank()) {
            return ranges;
        }

        for (String period : periodText.replace("\"", "").split(",")) {
            String hours = period.replaceAll("(?i)h", "").trim();
            if (hours.isEmpty() || hours.toLowerCase().contains("none")) {
                continue;
            }
            String[] bounds = hours.split("-");
            if (bounds.length == 2 && !bounds[0].isBlank() && !bounds[1].isBlank()) {
                ranges.add(durationRange(bounds[0].trim(), bounds[1].trim()));
            }
        }

        return ranges;
    }

    private static Map<String, String> durationRange(String start, String end) {
        Map<String, String> range = new LinkedHashMap<>();
        range.put("start", start);
        range.put("end", end);
        return range;
    }

    private static Map<String, Boolean> midasFrom(JsonNode midas) {
        Map<String, Boolean> values = new LinkedHashMap<>();
        if (midas == null || !midas.isObject()) {
            return values;
        }

        for (String field : MIDAS_FIELDS) {
            JsonNode value = midas.get(field);
            values.put(field, value != null && value.isBoolean() && value.asBoolean());
        }

        return values;
    }

    private static String nodeText(JsonNode node) {
        if (node == null || node.isNull()) {
            return null;
        }
        String text = node.asString();
        return text == null || text.isBlank() ? null : text;
    }

    private static void addItemToList(List<String> list, String item) {
        if (item == null || item.isBlank()) {
            return;
        }
        for (String part : item.split(",")) {
            String token = part.trim();
            if (token.isEmpty() || token.equalsIgnoreCase("none")) {
                continue;
            }
            list.add(token);
        }
    }

    private static double calculateDuration(JsonNode durationNode) {
        if (durationNode == null || !durationNode.isObject()) {
            return 0;
        }
        JsonNode startNode = durationNode.get("start");
        JsonNode endNode = durationNode.get("end");
        if (startNode == null || startNode.isNull() || endNode == null || endNode.isNull()) {
            return 0;
        }
        double startHour = startNode.asDouble();
        double endHour = endNode.asDouble();
        double duration = endHour - startHour;

        BigDecimal bigDecimal = new BigDecimal(duration);
        bigDecimal = bigDecimal.setScale(1, RoundingMode.HALF_UP);

        return bigDecimal.doubleValue();
    }

    private static double parseDuration(String duration) {
        if (duration == null || duration.toLowerCase().contains("none")) {
            return 0;
        }

        String[] hours = duration.split("-");
        if (hours.length != 2) {
            return 0;
        }
        try {
            return Double.parseDouble(hours[1].trim()) - Double.parseDouble(hours[0].trim());
        } catch (NumberFormatException ex) {
            return 0;
        }
    }
}