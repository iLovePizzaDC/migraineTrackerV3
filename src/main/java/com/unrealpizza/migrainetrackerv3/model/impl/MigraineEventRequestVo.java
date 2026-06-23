package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.DurationRequest;
import com.unrealpizza.migrainetrackerv3.model.capi.Midas;
import com.unrealpizza.migrainetrackerv3.model.capi.MigraineEventRequest;

import java.util.List;

public class MigraineEventRequestVo implements MigraineEventRequest {
    private List<DurationRequest> duration;
    private String intensity;
    private String[] symptoms;
    private String medicine;
    private String effectiveness;
    private Midas midas;
    private String accessToken;

    @Override
    public List<DurationRequest> getDuration() {
        return duration;
    }

    @Override
    public void setDuration(List<DurationRequest> duration) {
        this.duration = duration;
    }

    @Override
    public String getIntensity() {
        return intensity;
    }

    @Override
    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    @Override
    public String[] getSymptoms() {
        return symptoms;
    }

    @Override
    public void setSymptoms(String[] symptoms) {
        this.symptoms = symptoms;
    }

    @Override
    public String getMedicine() {
        return medicine;
    }

    @Override
    public void setMedicine(String medicine) {
        this.medicine = medicine;
    }

    @Override
    public String getEffectiveness() {
        return effectiveness;
    }

    @Override
    public void setEffectiveness(String effectiveness) {
        this.effectiveness = effectiveness;
    }

    @Override
    public Midas getMidas() {
        return midas;
    }

    @Override
    public void setMidas(Midas midas) {
        this.midas = midas;
    }

    @Override
    public String getAccessToken() {
        return accessToken;
    }

    @Override
    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}