package com.vet.billing.infrastructure.adapters.input.rest;

import com.vet.billing.application.dto.PaymentRequest;
import com.vet.billing.application.dto.PaymentResponse;
import com.vet.billing.application.usecase.PaymentUseCases;
import com.vet.billing.domain.model.Payment;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentUseCases paymentUseCases;

    public PaymentController(PaymentUseCases paymentUseCases) {
        this.paymentUseCases = paymentUseCases;
    }

    @GetMapping("/invoice/{invoiceId}")
    public ResponseEntity<List<PaymentResponse>> getByInvoice(@PathVariable Long invoiceId) {
        List<Payment> payments = paymentUseCases.getPaymentsByInvoice(invoiceId);
        return ResponseEntity.ok(toResponseList(payments));
    }

    @PostMapping
    public ResponseEntity<PaymentResponse> create(@Valid @RequestBody PaymentRequest request) {
        Payment payment = toDomain(request);
        Payment created = paymentUseCases.createPayment(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @GetMapping("/daily-summary")
    public ResponseEntity<BigDecimal> getDailySummary(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        BigDecimal summary = paymentUseCases.getDailySummary(date);
        return ResponseEntity.ok(summary);
    }

    private Payment toDomain(PaymentRequest request) {
        Payment payment = new Payment();
        payment.setInvoiceId(request.getInvoiceId());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setReference(request.getReference());
        return payment;
    }

    private PaymentResponse toResponse(Payment payment) {
        PaymentResponse response = new PaymentResponse();
        response.setId(payment.getId());
        response.setInvoiceId(payment.getInvoiceId());
        response.setAmount(payment.getAmount());
        response.setPaymentMethod(payment.getPaymentMethod());
        response.setPaymentDate(payment.getPaymentDate());
        response.setReference(payment.getReference());
        return response;
    }

    private List<PaymentResponse> toResponseList(List<Payment> payments) {
        return payments.stream().map(this::toResponse).collect(Collectors.toList());
    }
}
