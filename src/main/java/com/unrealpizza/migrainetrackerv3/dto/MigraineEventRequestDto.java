package com.unrealpizza.migrainetrackerv3.dto;

import com.fasterxml.jackson.annotation.JsonInclude;

import java.util.List;
import java.util.Map;

@JsonInclude(JsonInclude.Include.NON_NULL)
public class MigraineEventRequestDto {

    private List<DurationRequestDto> duration;
    private String intensity;
    private String[] symptoms;
    private Map<String, Integer> medicine;
    private Map<String, Integer> effectiveness;
    private MidasDto midas;
    private String accessToken;

    public List<DurationRequestDto> getDuration() {
        return duration;
    }

    public void setDuration(List<DurationRequestDto> duration) {
        this.duration = duration;
    }

    public String getIntensity() {
        return intensity;
    }

    public void setIntensity(String intensity) {
        this.intensity = intensity;
    }

    public String[] getSymptoms() {
        return symptoms;
    }

    public void setSymptoms(String[] symptoms) {
        this.symptoms = symptoms;
    }

    public Map<String, Integer> getMedicine() {
        return medicine;
    }

    public void setMedicine(Map<String, Integer> medicine) {
        this.medicine = medicine;
    }

    public Map<String, Integer> getEffectiveness() {
        return effectiveness;
    }

    public void setEffectiveness(Map<String, Integer> effectiveness) {
        this.effectiveness = effectiveness;
    }

    public MidasDto getMidas() {
        return midas;
    }

    public void setMidas(MidasDto midas) {
        this.midas = midas;
    }

    public String getAccessToken() {
        return accessToken;
    }

    public void setAccessToken(String accessToken) {
        this.accessToken = accessToken;
    }
}