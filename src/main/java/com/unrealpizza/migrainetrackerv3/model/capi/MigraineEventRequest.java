package com.unrealpizza.migrainetrackerv3.model.capi;

public interface MigraineEventRequest {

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
