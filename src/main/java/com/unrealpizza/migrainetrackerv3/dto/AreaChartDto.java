package com.unrealpizza.migrainetrackerv3.dto;

import com.unrealpizza.migrainetrackerv3.enums.ChartType;

import java.util.List;

// TODO add interface for possibly more charts
public class AreaChartDto {

    private ChartType type;
    private List<Integer> dataPoints;
    private List<String> labels;

    public AreaChartDto(ChartType type, List<Integer> dataPoints, List<String> labels) {
        this.type = type;
        this.dataPoints = dataPoints;
        this.labels = labels;
    }

    public ChartType getType() {
        return type;
    }

    public void setType(ChartType type) {
        this.type = type;
    }

    public List<Integer> getDataPoints() {
        return dataPoints;
    }

    public void setDataPoints(List<Integer> dataPoints) {
        this.dataPoints = dataPoints;
    }

    public List<String> getLabels() {
        return labels;
    }

    public void setLabels(List<String> labels) {
        this.labels = labels;
    }
}
