package com.unrealpizza.migrainetrackerv3.model.capi;

public interface Medicine {

    Integer getMedicineId();

    void setMedicineId(Integer medicineId);

    String getName();

    void setName(String name);

    String getAbbreviation();

    void setAbbreviation(String abbreviation);

    String getType();

    void setType(String type);
}
