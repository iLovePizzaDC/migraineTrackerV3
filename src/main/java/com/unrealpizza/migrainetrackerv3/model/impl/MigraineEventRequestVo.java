package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.MigraineEventRequest;

public class MigraineEventRequestVo implements MigraineEventRequest {

    private String token;
    private String startDate;
    private String endDate;
    private String duration;
    private String intensity;
    private String symptoms;
    private String medicine;
    private String effectiveness;
    private String accessToken;

    @Override
    public String getToken() {

        return token;
    }

    @Override
    public void setToken(String token) {

        this.token = token;
    }

    @Override
    public String getStartDate() {

        return startDate;
    }

    @Override
    public void setStartDate(String startDate) {

        this.startDate = startDate;
    }

    @Override
    public String getEndDate() {

        return endDate;
    }

    @Override
    public void setEndDate(String endDate) {

        this.endDate = endDate;
    }

    @Override
    public String getDuration() {

        return duration;
    }

    @Override
    public void setDuration(String duration) {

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
    public String getSymptoms() {

        return symptoms;
    }

    @Override
    public void setSymptoms(String symptoms) {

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
    public String getAccessToken() {

        return accessToken;
    }

    @Override
    public void setAccessToken(String accessToken) {

        this.accessToken = accessToken;
    }
}