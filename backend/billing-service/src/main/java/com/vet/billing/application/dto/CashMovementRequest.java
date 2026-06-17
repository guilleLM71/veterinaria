package com.vet.billing.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class CashMovementRequest {
    @NotNull
    private Long cashRegisterId;
    @NotBlank
    private String type;
    @NotNull @Positive
    private BigDecimal amount;
    private String paymentMethod;
    private String description;
    private String reference;
    private String createdBy;

    public Long getCashRegisterId() { return cashRegisterId; }
    public void setCashRegisterId(Long cashRegisterId) { this.cashRegisterId = cashRegisterId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getReference() { return reference; }
    public void setReference(String reference) { this.reference = reference; }
    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }
}
