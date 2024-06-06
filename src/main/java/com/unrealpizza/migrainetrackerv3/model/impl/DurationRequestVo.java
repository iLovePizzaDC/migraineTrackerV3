package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.DurationRequest;

public class DurationRequestVo implements DurationRequest {

    private String start;
    private String end;

    @Override
    public String getStart() {

        return start;
    }

    @Override
    public void setStart(String start) {

        this.start = start;
    }

    @Override
    public String getEnd() {

        return end;
    }

    @Override
    public void setEnd(String end) {

        this.end = end;
    }
}
