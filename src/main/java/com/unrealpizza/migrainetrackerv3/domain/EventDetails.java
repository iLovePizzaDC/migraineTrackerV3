package com.unrealpizza.migrainetrackerv3.domain;

import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

public class EventDetails {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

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
            intensity = eventDetail.get("intensity").asString();
        } else {
            Map<String, String> detail = generateEventDetailMap(description);
            intensity = detail.get("INT").replace("\"", "");
        }

        return intensity;
    }

    public static List<String> collectSymptomsOfEvent(String description) {
        List<String> symptoms = new ArrayList<>();

        JsonNode eventDetail = parseAsJsonObjectOrNull(description);
        if (eventDetail != null) {
            JsonNode eventSymptomsElement = eventDetail.get("symptoms");

            if (eventSymptomsElement != null && eventSymptomsElement.isArray()) {
                for (JsonNode element : eventSymptomsElement) {
                    symptoms.add(element.asString());
                }
            } else {
                throw new IllegalStateException("Symptoms field is not a JSON array or is missing.");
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

            if (eventMedicineElement == null) {
                return medicines;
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

            if (eventEffectivenessElement.isArray()) {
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

    private static void addItemToList(List<String> list, String item) {
        if (!item.equals("none") && !item.isEmpty()) {
            list.addAll(Arrays.asList(item.split(",")));
        }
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