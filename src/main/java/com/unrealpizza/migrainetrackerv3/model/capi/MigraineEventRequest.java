package com.unrealpizza.migrainetrackerv3.model.capi;

public interface MigraineEventRequest {

    String getToken();

    void setToken(String token);

    String getStartDate();

    void setStartDate(String startDate);

    String getEndDate();

    void setEndDate(String endDate);

    String getDuration();

    void setDuration(String duration);

    String getIntensity();

    void setIntensity(String intensity);

    String getSymptoms();

    void setSymptoms(String symptoms);

    String getMedicine();

    void setMedicine(String medicine);

    String getEffectiveness();

    void setEffectiveness(String effectiveness);

    String getAccessToken();

    void setAccessToken(String accessToken);
}
