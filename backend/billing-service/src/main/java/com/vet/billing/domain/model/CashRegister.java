package com.vet.billing.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class CashRegister {
    private Long id;
    private LocalDateTime openingDate;
    private LocalDateTime closingDate;
    private BigDecimal initialAmount;
    private BigDecimal finalAmount;
    private String status;
    private String createdBy;
    private String observations;

    public CashRegister() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public LocalDateTime getOpeningDate() { return openingDate; }
    public void setOpeningDate(LocalDateTime openingDate) { this.openingDate = openingDate; }
    public LocalDateTime getClosingDate() { return closingDate; }
    public void setClosingDate(LocalDateTime closingDate) { this.closingDate = closingDate; }
    public BigDecimal getInitialAmount() { return initialAmount; }
    public void setInitialAmount(BigDecimal initialAmount) { this.initialAmount = initialAmount; }
    public BigDecimal getFinalAmount() { return finalAmount; }
    public void setFinalAmount(BigDecimal finalAmount) { this.finalAmount = finalAmount; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
}
