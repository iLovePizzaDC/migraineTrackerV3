package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Date;

public class DateVo implements Date {

    private String date;

    @Override
    public String getDate() {

        return date;
    }

    @Override
    public void setDate(String date) {

        this.date = date;
    }
}
