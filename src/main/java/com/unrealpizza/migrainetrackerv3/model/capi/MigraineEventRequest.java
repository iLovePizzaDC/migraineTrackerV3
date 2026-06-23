package com.unrealpizza.migrainetrackerv3.model.capi;

import java.util.List;

public interface MigraineEventRequest {

    List<DurationRequest> getDuration();

    void setDuration(List<DurationRequest> duration);

    String getIntensity();

    void setIntensity(String intensity);

    String[] getSymptoms();

    void setSymptoms(String[] symptoms);

    String getMedicine();

    void setMedicine(String medicine);

    String getEffectiveness();

    void setEffectiveness(String effectiveness);

    Midas getMidas();

    void setMidas(Midas midas);

    String getAccessToken();

    void setAccessToken(String accessToken);
}
