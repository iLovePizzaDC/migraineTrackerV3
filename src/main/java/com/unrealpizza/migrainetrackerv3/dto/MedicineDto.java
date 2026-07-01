package com.unrealpizza.migrainetrackerv3.dto;

public class MedicineDto {

    private Integer medicine_id;
    private String name;
    private String abbreviation;
    private String type;

    public Integer getMedicineId() {
        return medicine_id;
    }

    public void setMedicineId(Integer medicineId) {
        this.medicine_id = medicineId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getAbbreviation() {
        return abbreviation;
    }

    public void setAbbreviation(String abbreviation) {
        this.abbreviation = abbreviation;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }
}
