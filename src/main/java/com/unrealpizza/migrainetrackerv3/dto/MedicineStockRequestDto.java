package com.unrealpizza.migrainetrackerv3.dto;

public class MedicineStockRequestDto {

    private String medicineId;
    private Integer quantity;
    private Integer lowStockAt;

    public String getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getLowStockAt() {
        return lowStockAt;
    }

    public void setLowStockAt(Integer lowStockAt) {
        this.lowStockAt = lowStockAt;
    }
}
