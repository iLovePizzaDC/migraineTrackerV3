package com.unrealpizza.migrainetrackerv3.model.impl;

import com.unrealpizza.migrainetrackerv3.model.capi.Medicine;

public class MedicineVo implements Medicine {

    private String name;
    private String abbreviation;
    private String type;

    @Override
    public String getName() {

        return name;
    }

    @Override
    public void setName(String name) {

        this.name = name;
    }

    @Override
    public String getAbbreviation() {

        return abbreviation;
    }

    @Override
    public void setAbbreviation(String abbreviation) {

        this.abbreviation = abbreviation;
    }

    @Override
    public String getType() {

        return type;
    }

    @Override
    public void setType(String type) {

        this.type = type;
    }
}
