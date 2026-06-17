package com.vet.inventory.application.dto;

public class LowStockAlert {
    private String productName;
    private Integer currentStock;
    private Integer minStock;

    public LowStockAlert() {}

    public LowStockAlert(String productName, Integer currentStock, Integer minStock) {
        this.productName = productName;
        this.currentStock = currentStock;
        this.minStock = minStock;
    }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }
    public Integer getCurrentStock() { return currentStock; }
    public void setCurrentStock(Integer currentStock) { this.currentStock = currentStock; }
    public Integer getMinStock() { return minStock; }
    public void setMinStock(Integer minStock) { this.minStock = minStock; }
}
