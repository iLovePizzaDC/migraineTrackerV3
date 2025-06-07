package com.unrealpizza.migrainetrackerv3.model.capi;

import com.unrealpizza.migrainetrackerv3.model.impl.DurationRequestVo;
import com.unrealpizza.migrainetrackerv3.model.impl.MidasVo;

import java.util.List;

public interface MigraineEventRequest {

    List<DurationRequestVo> getDuration();

    void setDuration(List<DurationRequestVo> duration);

    String getIntensity();

    void setIntensity(String intensity);

    String[] getSymptoms();

    void setSymptoms(String[] symptoms);

    String getMedicine();

    void setMedicine(String medicine);

    String getEffectiveness();

    void setEffectiveness(String effectiveness);

    MidasVo getMidas();

    void setMidas(MidasVo midas);

    String getAccessToken();

    void setAccessToken(String accessToken);
}
