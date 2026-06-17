package com.vet.billing.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;

public class InvoiceRequest {
    @NotNull
    private Long clientId;
    @NotBlank
    private String clientName;
    private Long appointmentId;
    private String paymentMethod;
    @NotNull
    private List<InvoiceDetailRequest> details;

    public Long getClientId() { return clientId; }
    public void setClientId(Long clientId) { this.clientId = clientId; }
    public String getClientName() { return clientName; }
    public void setClientName(String clientName) { this.clientName = clientName; }
    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }
    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }
    public List<InvoiceDetailRequest> getDetails() { return details; }
    public void setDetails(List<InvoiceDetailRequest> details) { this.details = details; }
}
