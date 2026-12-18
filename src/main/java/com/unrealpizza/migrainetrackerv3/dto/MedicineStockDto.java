package com.unrealpizza.migrainetrackerv3.dto;

public class MedicineStockDto {

    private String id;
    private String medicineId;
    private int quantity;
    private int lowStockAt;

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getMedicineId() {
        return medicineId;
    }

    public void setMedicineId(String medicineId) {
        this.medicineId = medicineId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public int getLowStockAt() {
        return lowStockAt;
    }

    public void setLowStockAt(int lowStockAt) {
        this.lowStockAt = lowStockAt;
    }
}
