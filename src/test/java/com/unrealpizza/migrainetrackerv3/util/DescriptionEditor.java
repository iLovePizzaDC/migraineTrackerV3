package com.unrealpizza.migrainetrackerv3.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

public class DescriptionEditor {

    private final String[] medicine;
    private final String[] effectiveness;
    private final String intensity;
    private final String[] symptoms;
    private final String startHour;
    private final String endHour;

    public DescriptionEditor(String[] medicine, String[] effectiveness, String intensity, String[] symptoms, String startHour, String endHour) {

        this.medicine = medicine;
        this.effectiveness = effectiveness;
        this.intensity = intensity;
        this.symptoms = symptoms;
        this.startHour = startHour;
        this.endHour = endHour;
    }

    public String getDescription() {

        JsonObject jsonObject = new JsonObject();

        JsonArray medicineArray = new JsonArray();
        for (String med : medicine) {
            medicineArray.add(med);
        }
        jsonObject.add("medicine", medicineArray);

        JsonArray effectivenessArray = new JsonArray();
        for (String eff : effectiveness) {
            effectivenessArray.add(eff);
        }
        jsonObject.add("effectiveness", effectivenessArray);

        jsonObject.addProperty("intensity", intensity);

        JsonArray symptomsArray = new JsonArray();
        for (String sym : symptoms) {
            symptomsArray.add(sym);
        }
        jsonObject.add("symptoms", symptomsArray);

        JsonObject durationObject = new JsonObject();
        durationObject.addProperty("start", startHour);
        durationObject.addProperty("end", endHour);
        jsonObject.add("duration", durationObject);

        Gson gson = new Gson();

        return gson.toJson(jsonObject);
    }
}
