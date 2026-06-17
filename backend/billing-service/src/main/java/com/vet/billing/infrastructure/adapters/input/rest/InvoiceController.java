package com.vet.billing.infrastructure.adapters.input.rest;

import com.vet.billing.application.dto.*;
import com.vet.billing.application.usecase.InvoiceUseCases;
import com.vet.billing.domain.model.Invoice;
import com.vet.billing.domain.model.InvoiceDetail;
import jakarta.validation.Valid;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/invoices")
public class InvoiceController {

    private final InvoiceUseCases invoiceUseCases;

    public InvoiceController(InvoiceUseCases invoiceUseCases) {
        this.invoiceUseCases = invoiceUseCases;
    }

    @GetMapping
    public ResponseEntity<List<InvoiceResponse>> getAll() {
        List<Invoice> invoices = invoiceUseCases.getAllInvoices();
        return ResponseEntity.ok(toResponseList(invoices));
    }

    @GetMapping("/{id}")
    public ResponseEntity<InvoiceResponse> getById(@PathVariable Long id) {
        return invoiceUseCases.getInvoiceById(id)
                .map(invoice -> ResponseEntity.ok(toResponse(invoice)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/client/{clientId}")
    public ResponseEntity<List<InvoiceResponse>> getByClient(@PathVariable Long clientId) {
        List<Invoice> invoices = invoiceUseCases.getInvoicesByClient(clientId);
        return ResponseEntity.ok(toResponseList(invoices));
    }

    @GetMapping("/status/{status}")
    public ResponseEntity<List<InvoiceResponse>> getByStatus(@PathVariable String status) {
        List<Invoice> invoices = invoiceUseCases.getInvoicesByStatus(status);
        return ResponseEntity.ok(toResponseList(invoices));
    }

    @GetMapping("/date-range")
    public ResponseEntity<List<InvoiceResponse>> getByDateRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        LocalDateTime startDateTime = start.atStartOfDay();
        LocalDateTime endDateTime = end.atTime(LocalTime.MAX);
        List<Invoice> invoices = invoiceUseCases.getInvoicesByDateRange(startDateTime, endDateTime);
        return ResponseEntity.ok(toResponseList(invoices));
    }

    @PostMapping
    public ResponseEntity<InvoiceResponse> create(@Valid @RequestBody InvoiceRequest request) {
        Invoice invoice = toDomain(request);
        Invoice created = invoiceUseCases.createInvoice(invoice);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<InvoiceResponse> updateStatus(
            @PathVariable Long id,
            @RequestBody String status) {
        if (status.startsWith("\"") && status.endsWith("\"")) {
            status = status.substring(1, status.length() - 1);
        }
        Invoice updated = invoiceUseCases.updateInvoiceStatus(id, status);
        return ResponseEntity.ok(toResponse(updated));
    }

    @GetMapping("/dashboard-stats")
    public ResponseEntity<BillingDashboardStats> getDashboardStats() {
        return ResponseEntity.ok(invoiceUseCases.getDashboardStats());
    }

    private Invoice toDomain(InvoiceRequest request) {
        Invoice invoice = new Invoice();
        invoice.setClientId(request.getClientId());
        invoice.setClientName(request.getClientName());
        invoice.setAppointmentId(request.getAppointmentId());
        invoice.setPaymentMethod(request.getPaymentMethod());

        List<InvoiceDetail> details = request.getDetails().stream()
                .map(this::toDetailDomain)
                .collect(Collectors.toList());
        invoice.setDetails(details);

        return invoice;
    }

    private InvoiceDetail toDetailDomain(InvoiceDetailRequest request) {
        InvoiceDetail detail = new InvoiceDetail();
        detail.setProductId(request.getProductId());
        detail.setDescription(request.getDescription());
        detail.setQuantity(request.getQuantity());
        detail.setUnitPrice(request.getUnitPrice());
        return detail;
    }

    private InvoiceResponse toResponse(Invoice invoice) {
        InvoiceResponse response = new InvoiceResponse();
        response.setId(invoice.getId());
        response.setInvoiceNumber(invoice.getInvoiceNumber());
        response.setClientId(invoice.getClientId());
        response.setClientName(invoice.getClientName());
        response.setAppointmentId(invoice.getAppointmentId());
        response.setSubtotal(invoice.getSubtotal());
        response.setTax(invoice.getTax());
        response.setTotal(invoice.getTotal());
        response.setStatus(invoice.getStatus());
        response.setPaymentMethod(invoice.getPaymentMethod());
        response.setCreatedAt(invoice.getCreatedAt());
        response.setUpdatedAt(invoice.getUpdatedAt());
        response.setCreatedBy(invoice.getCreatedBy());

        if (invoice.getDetails() != null) {
            response.setDetails(invoice.getDetails().stream()
                    .map(this::toDetailResponse)
                    .collect(Collectors.toList()));
        }

        return response;
    }

    private InvoiceDetailResponse toDetailResponse(InvoiceDetail detail) {
        InvoiceDetailResponse response = new InvoiceDetailResponse();
        response.setId(detail.getId());
        response.setProductId(detail.getProductId());
        response.setDescription(detail.getDescription());
        response.setQuantity(detail.getQuantity());
        response.setUnitPrice(detail.getUnitPrice());
        response.setSubtotal(detail.getSubtotal());
        return response;
    }

    private List<InvoiceResponse> toResponseList(List<Invoice> invoices) {
        return invoices.stream().map(this::toResponse).collect(Collectors.toList());
    }
}
