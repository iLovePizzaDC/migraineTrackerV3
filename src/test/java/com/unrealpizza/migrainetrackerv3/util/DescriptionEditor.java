package com.unrealpizza.migrainetrackerv3.util;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.unrealpizza.migrainetrackerv3.model.impl.DurationRequestVo;

import java.util.List;

public class DescriptionEditor {

    private final String[] medicine;
    private final String[] effectiveness;
    private final String intensity;
    private final String[] symptoms;
    private final List<DurationRequestVo> duration;

    public DescriptionEditor(String[] medicine, String[] effectiveness, String intensity, String[] symptoms, List<DurationRequestVo> duration) {

        this.medicine = medicine;
        this.effectiveness = effectiveness;
        this.intensity = intensity;
        this.symptoms = symptoms;
        this.duration = duration;
    }

    public String getDescription() {

        Gson gson = new Gson();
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

        JsonArray symptomsJsonArray = new JsonArray();

        for (String symptom : symptoms) {
            symptomsJsonArray.add(symptom);
        }

        jsonObject.add("symptoms", symptomsJsonArray);

        jsonObject.add("duration", new Gson().toJsonTree(duration));

        return gson.toJson(jsonObject);
    }
}
