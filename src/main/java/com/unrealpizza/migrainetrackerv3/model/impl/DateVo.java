package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Date;

public class DateVo implements Date {

    private String date;
    private String timeZone;

    @Override
    public String getDate() {

        return date;
    }

    @Override
    public void setDate(String date) {

        this.date = date;
    }

    @Override
    public String getTimeZone() {

        return timeZone;
    }

    @Override
    public void setTimeZone(String timeZone) {

        this.timeZone = timeZone;
    }
}
