package com.unrealpizza.migrainetrackerv3.service.impl;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.unrealpizza.migrainetrackerv3.model.impl.EventVo;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class EventDetailFilter {

    private EventVo event;
    private List<EventVo> filteredEvents;
    private String filter;

    public EventDetailFilter(EventVo event, List<EventVo> filteredEvents, String filter) {

        this.event = event;
        this.filteredEvents = filteredEvents;
        this.filter = filter;
    }

    public List<EventVo> filterMigraineDetails() {

        filterDuration(event, filteredEvents);
        filterIntensity(event, filteredEvents);
        filterSymptoms(event, filteredEvents);
        filterMedicine(event, filteredEvents);
        filterEffectiveness(event, filteredEvents);

        return filteredEvents;
    }

    private void filterDuration(EventVo event, List<EventVo> filteredEvents) {

        String eventDescription = event.getDescription();
        String duration = collectDurationOfEvent(eventDescription);

        String[] splitFilters = filter.split("&");

        for (String filterItem : splitFilters) {


            if(isNumeric(filterItem) && Integer.parseInt(duration) <= Integer.parseInt(filterItem)){

                filteredEvents.add(event);
                break;
            }
        }
    }


    private void filterIntensity(EventVo event, List<EventVo> filteredEvents) {

    }

    private void filterSymptoms(EventVo event, List<EventVo> filteredEvents) {

    }

    private void filterMedicine(EventVo event, List<EventVo> filteredEvents) {

    }

    private void filterEffectiveness(EventVo event, List<EventVo> filteredEvents) {

    }

    public static boolean isJsonObject(String json) {

        try {

            JsonElement element = JsonParser.parseString(json);

            return element.isJsonObject();
        } catch (JsonSyntaxException e) {

            return false;
        }
    }

    private String collectDurationOfEvent(String description) {

        String duration;

        if(isJsonObject(description)){

             JsonObject eventDetail = JsonParser.parseString(description).getAsJsonObject();

             int startHour = eventDetail.get("duration").getAsJsonObject().get("start").getAsInt();
             int endHour = eventDetail.get("duration").getAsJsonObject().get("end").getAsInt();

             duration = String.valueOf(endHour - startHour);
        }else {

            duration = String.valueOf(calculateDeprecatedDuration(description));
        }

        return duration;
    }

    private int calculateDeprecatedDuration(String description) {

        int sumHours = 0;
        Map<String, String> eventDetail = generateEventDetailMap(description);
        String eventDuration = eventDetail.get("PD").replaceAll("h", "");

        if(eventDuration.contains(",")){

            String[] splitEventDuration = eventDuration.split(",");

            for(String currentDuration : splitEventDuration) {

                if(!currentDuration.toLowerCase().contains("none")) {

                    int startHour = Integer.parseInt(currentDuration.split("-")[0]);
                    int endHour = Integer.parseInt(currentDuration.split("-")[1]);
                    sumHours += endHour - startHour;
                }
            }
        }else {

            if(!eventDuration.toLowerCase().contains("none")) {

                int startHour = Integer.parseInt(eventDuration.split("-")[0]);
                int endHour = Integer.parseInt(eventDuration.split("-")[1]);
                sumHours += endHour - startHour;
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

    private static boolean isNumeric(String str) {

        try {

            Integer.parseInt(str);

            return true;
        } catch (NumberFormatException e) {

            return false;
        }
    }
}
