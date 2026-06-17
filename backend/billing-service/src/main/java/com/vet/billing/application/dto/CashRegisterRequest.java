package com.vet.billing.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public class CashRegisterRequest {
    @NotNull
    private BigDecimal initialAmount;
    @NotBlank
    private String createdBy;
    private String observations;

    public BigDecimal getInitialAmount() { return initialAmount; }
    public void setInitialAmount(BigDecimal initialAmount) { this.initialAmount = initialAmount; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
    public String getObservations() { return observations; }
    public void setObservations(String observations) { this.observations = observations; }
}
