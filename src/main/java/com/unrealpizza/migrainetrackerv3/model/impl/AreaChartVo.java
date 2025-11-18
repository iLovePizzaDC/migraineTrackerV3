package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.AreaChart;
import com.unrealpizza.migrainetrackerv3.model.capi.ChartType;

import java.util.List;

public class AreaChartVo implements AreaChart {
    private ChartType type;
    private List<Integer> dataPoints;
    private List<String> labels;

    public AreaChartVo(ChartType type, List<Integer> dataPoints, List<String> labels) {
        this.type = type;
        this.dataPoints = dataPoints;
        this.labels = labels;
    }

    @Override
    public ChartType getType() {
        return type;
    }

    @Override
    public void setType(ChartType type) {
        this.type = type;
    }

    @Override
    public List<Integer> getDataPoints() {
        return dataPoints;
    }

    @Override
    public void setDataPoints(List<Integer> dataPoints) {
        this.dataPoints = dataPoints;
    }

    @Override
    public List<String> getLabels() {
        return labels;
    }

    @Override
    public void setLabels(List<String> labels) {
        this.labels = labels;
    }
}
