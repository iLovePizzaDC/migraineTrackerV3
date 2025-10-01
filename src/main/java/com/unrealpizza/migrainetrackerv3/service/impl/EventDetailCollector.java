package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.*;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class EventDetailCollector {

    public static double collectDurationOfEvent(String description) {
        double duration = 0;

        if (isJsonObject(description)) {
            JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();
            JsonArray durationsElement = eventDetail.get("duration").getAsJsonArray();

            if (durationsElement != null) {
                duration = processDurationsElement(durationsElement);
            }
        } else {
            duration = calculateDeprecatedDurations(description);
        }

        return duration;
    }

    public static String collectIntensityOfEvent(String description) {
        String intensity;

        if(isJsonObject(description)){
            JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();
            intensity = eventDetail.get("intensity").getAsString();
        }else{
            Map<String, String> eventDetail = EventDetailCollector.generateEventDetailMap(description);
            intensity = eventDetail.get("INT").replaceAll("\"", "");
        }

        return intensity;
    }

    public static List<String> collectSymptomsOfEvent(String description) {
        List<String> symptoms = new ArrayList<>();

        if (isJsonObject(description)) {
            JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();
            JsonElement eventSymptomsElement = eventDetail.get("symptoms");

            if (eventSymptomsElement != null && eventSymptomsElement.isJsonArray()) {
                JsonArray eventSymptoms = eventSymptomsElement.getAsJsonArray();

                for (JsonElement element : eventSymptoms) {
                    symptoms.add(element.getAsString());
                }
            } else {
                throw new IllegalStateException("Symptoms field is not a JSON array or is missing.");
            }
        } else {
            Map<String, String> eventDetail = EventDetailCollector.generateEventDetailMap(description);
            String eventSymptomsString = eventDetail.get("SYM");
            addItemToList(symptoms, eventSymptomsString);
        }

        return symptoms;
    }

    public static List<String> collectMedicinesOfEvent(String description) {
        List<String> medicines = new ArrayList<>();

        if (isJsonObject(description)) {
            JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();
            JsonElement eventMedicineElement = eventDetail.get("medicine");

            if (eventMedicineElement.isJsonArray()) {
                JsonArray eventMedicineArray = eventMedicineElement.getAsJsonArray();

                for (JsonElement medicineElement : eventMedicineArray) {
                    addItemToList(medicines, medicineElement.getAsString());
                }
            } else if (eventMedicineElement.isJsonPrimitive()) {
                addItemToList(medicines, eventMedicineElement.getAsString());
            }
        } else {
            Map<String, String> eventDetail = EventDetailCollector.generateEventDetailMap(description);
            String eventMedicineString = eventDetail.get("MED");
            addItemToList(medicines, eventMedicineString);
        }

        return medicines;
    }

    public static List<String> collectEffectivenessOfEvent(String description) {
        List<String> effectiveness = new ArrayList<>();

        if (isJsonObject(description)) {
            JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();
            JsonElement eventEffectivenessElement = eventDetail.get("effectiveness");

            if (eventEffectivenessElement.isJsonArray()) {
                JsonArray eventEffectivenessArray = eventEffectivenessElement.getAsJsonArray();

                for (JsonElement effectivenessElement : eventEffectivenessArray) {
                    addItemToList(effectiveness, effectivenessElement.getAsString());
                }
            } else if (eventEffectivenessElement.isJsonPrimitive()) {
                addItemToList(effectiveness, eventEffectivenessElement.getAsString());
            }
        } else {
            Map<String, String> eventDetail = EventDetailCollector.generateEventDetailMap(description);
            String eventEffectivenessString = eventDetail.get("EFF");
            addItemToList(effectiveness, eventEffectivenessString);
        }

        return effectiveness;
    }

    public static List<String> collectMidasCriteriaOfEvent(String description) {
        List<String> midasCriteria = new ArrayList<>();

        if (isJsonObject(description)) {
            JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();
            JsonObject eventMidasElement = eventDetail.get("midas").getAsJsonObject();

            if (eventMidasElement != null) {
                for (Map.Entry<String, JsonElement> entry : eventMidasElement.entrySet()) {
                    String key = entry.getKey();
                    JsonElement value = entry.getValue();

                    if (value.isJsonPrimitive() && value.getAsBoolean()) {
                        addItemToList(midasCriteria, key);
                    }
                }
            }
        }

        return midasCriteria;
    }

    private static boolean isJsonObject(String json) {
        try {
            JsonElement element = JsonParser.parseString(json);

            return element.isJsonObject();
        } catch (JsonSyntaxException e) {
            return false;
        }
    }

    private static double processDurationsElement(JsonArray durationsArray) {
        double duration = 0;

        for (JsonElement durationElement : durationsArray) {
            duration += calculateDuration(durationElement);
        }

        return duration;
    }

    private static double calculateDeprecatedDurations(String description) {
        Map<String, String> eventDetail = generateEventDetailMap(description);
        String eventDuration = eventDetail.get("PD").replaceAll("h", "");

        String[] splitEventDuration = eventDuration.split(",");
        double sumHours = 0;
        for (String currentDuration : splitEventDuration) {
            if(!currentDuration.toLowerCase().contains("none")){
                sumHours += (int) parseDuration(currentDuration);
            }
        }

        return sumHours;
    }

    private static Map<String, String> generateEventDetailMap(String eventDescription){
        String[] eventDetail = eventDescription.split(";");
        Map<String, String> eventDetailMap = new HashMap<>();

        for (String pair : eventDetail) {
            String[] keyValue = pair.split(":");

            if (keyValue.length == 2) {
                String key = keyValue[0].trim();
                String value = keyValue[1].trim().replaceAll("\"", "");
                eventDetailMap.put(key, value);
            }
        }

        return eventDetailMap;
    }

    private static void addItemToList(List<String> list, String item) {
        if (!item.equals("none") && !item.isEmpty()) {
            list.addAll(Arrays.asList(item.toLowerCase().split(",")));
        }
    }

    private static double calculateDuration(JsonElement durationsElement) {
        JsonObject durationObject = durationsElement.getAsJsonObject();
        double startHour = durationObject.get("start").getAsDouble();
        double endHour = durationObject.get("end").getAsDouble();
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
