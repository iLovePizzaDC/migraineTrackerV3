package com.unrealpizza.migrainetrackerv3.domain;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class EventDetails {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();
    private static final List<String> MIDAS_FIELDS = List.of(
            "workMissed",
            "workImpaired",
            "choresMissed",
            "choresImpaired",
            "socialMissed"
    );

    public static String canonicalDescription(String description) {
        Map<String, Object> canonical = new LinkedHashMap<>();
        JsonNode parsedDescription = parseAsJsonObjectOrNull(description);

        List<Map<String, String>> duration = parsedDescription != null
                ? durationsFromJson(parsedDescription.get("duration"))
                : durationsFromLegacy(description);
        putWhenPresent(canonical, "duration", duration);

        String intensity = collectIntensityOfEvent(description);
        if (intensity != null && !intensity.isBlank()) {
            canonical.put("intensity", intensity);
        }

        List<String> symptoms = hasText(description) ? collectSymptomsOfEvent(description) : List.of();
        putWhenPresent(canonical, "symptoms", symptoms);

        Map<String, Integer> medicine = new LinkedHashMap<>();
        Map<String, String> effectiveness = new LinkedHashMap<>();
        if (hasText(description)) {
            countTakenMedicine(
                    collectMedicinesOfEvent(description),
                    collectEffectivenessOfEvent(description),
                    medicine,
                    effectiveness
            );
        }
        putWhenPresent(canonical, "medicine", medicine);
        putWhenPresent(canonical, "effectiveness", effectiveness);

        if (parsedDescription != null) {
            Map<String, Boolean> midas = midasFrom(parsedDescription.get("midas"));
            putWhenPresent(canonical, "midas", midas);
        }

        return JSON_MAPPER.writeValueAsString(canonical);
    }

    public static double collectDurationOfEvent(String description) {
        double duration = 0;

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
        if (eventDetail != null) {
            JsonNode durationsElement = eventDetail.get("duration");

            if (durationsElement != null && durationsElement.isArray()) {
                duration = processDurationsElement(durationsElement);
            }
        } else {
            duration = calculateDeprecatedDurations(description);
        }

        return duration;
    }

    public static String collectIntensityOfEvent(String description) {
        String intensity;

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
        if (eventDetail != null) {
            JsonNode intensityNode = eventDetail.get("intensity");
            intensity = intensityNode == null || intensityNode.isNull() ? null : intensityNode.asString();
        } else if (description != null && !description.isBlank()) {
            Map<String, String> detail = generateEventDetailMap(description);
            String legacyIntensity = detail.get("INT");
            intensity = legacyIntensity == null ? null : legacyIntensity.replace("\"", "");
        } else {
            intensity = null;
        }

        return intensity;
    }

    public static List<String> collectSymptomsOfEvent(String description) {
        List<String> symptoms = new ArrayList<>();

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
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
            } else {
                throw new IllegalStateException("Symptoms field is not a JSON array.");
            }
        } else {
            Map<String, String> detail = generateEventDetailMap(description);
            String eventSymptomsString = detail.get("SYM");
            addItemToList(symptoms, eventSymptomsString);
        }

        return symptoms;
    }

    public static List<String> collectMedicinesOfEvent(String description) {
        List<String> medicines = new ArrayList<>();

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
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
        } else {
            Map<String, String> detail = generateEventDetailMap(description);
            String eventMedicineString = detail.get("MED");
            addItemToList(medicines, eventMedicineString);
        }

        return medicines;
    }

    public static List<String> collectEffectivenessOfEvent(String description) {
        List<String> effectiveness = new ArrayList<>();

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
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
        } else {
            Map<String, String> detail = generateEventDetailMap(description);
            String eventEffectivenessString = detail.get("EFF");
            addItemToList(effectiveness, eventEffectivenessString);
        }

        return effectiveness;
    }

    public static List<String> collectMidasCriteriaOfEvent(String description) {
        List<String> midasCriteria = new ArrayList<>();

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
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
        String eventDuration = eventDetail.get("PD").replace("h", "");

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

    private static void countTakenMedicine(List<String> takenMedicines,
                                           List<String> takenEffectiveness,
                                           Map<String, Integer> medicineCounts,
                                           Map<String, String> effectivenessByMedicine) {
        Iterator<String> effectivenessValues = takenEffectiveness.iterator();
        for (String abbreviation : takenMedicines) {
            medicineCounts.merge(abbreviation, 1, Integer::sum);
            if (!effectivenessValues.hasNext()) {
                continue;
            }

            String effectivenessValue = effectivenessValues.next();
            if (effectivenessValue != null && !effectivenessValue.isBlank() && !effectivenessValue.equalsIgnoreCase("none")) {
                effectivenessByMedicine.putIfAbsent(abbreviation, effectivenessValue);
            }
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
        if (item == null || item.equals("none") || item.isEmpty()) {
            return;
        }
        list.addAll(Arrays.asList(item.split(",")));
    }

    private static double calculateDuration(JsonNode durationNode) {
        double startHour = durationNode.get("start").asDouble();
        double endHour = durationNode.get("end").asDouble();
        double duration = endHour - startHour;

        BigDecimal bigDecimal = new BigDecimal(duration);
        bigDecimal = bigDecimal.setScale(1, RoundingMode.HALF_UP);

        return bigDecimal.doubleValue();
    }

    private static double parseDuration(String duration) {
        if (duration.toLowerCase().contains("none")) {
            return 0;
        }

        String[] hours = duration.split("-");
        double startHour = Double.parseDouble(hours[0]);
        double endHour = Double.parseDouble(hours[1]);

        return endHour - startHour;
    }
}