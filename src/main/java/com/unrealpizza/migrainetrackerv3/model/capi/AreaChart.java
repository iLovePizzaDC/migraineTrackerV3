package com.unrealpizza.migrainetrackerv3.model.capi;

import java.util.List;

public interface AreaChart {
    ChartType getType();

    void setType(ChartType type);

    List<Integer> getDataPoints();

    void setDataPoints(List<Integer> dataPoints);

    List<String> getLabels();

    void setLabels(List<String> labels);
}
