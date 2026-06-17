package com.vet.inventory.infrastructure.adapters.input.rest;

import com.vet.inventory.application.dto.*;
import com.vet.inventory.application.usecase.PurchaseUseCase;
import com.vet.inventory.domain.model.Purchase;
import com.vet.inventory.domain.model.PurchaseDetail;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/purchases")
public class PurchaseController {
    private final PurchaseUseCase purchaseUseCase;

    public PurchaseController(PurchaseUseCase purchaseUseCase) {
        this.purchaseUseCase = purchaseUseCase;
    }

    @GetMapping
    public ResponseEntity<List<PurchaseResponse>> getAll() {
        List<PurchaseResponse> response = purchaseUseCase.findAll().stream()
                .map(this::toResponseWithDetails)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<PurchaseResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponseWithDetails(purchaseUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<PurchaseResponse> create(@Valid @RequestBody PurchaseRequest request) {
        Purchase purchase = toDomain(request);
        List<PurchaseDetail> details = toDetailDomain(request.getDetails());
        Purchase saved = purchaseUseCase.create(purchase, details);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponseWithDetails(saved));
    }

    @PutMapping("/{id}/status")
    public ResponseEntity<PurchaseResponse> updateStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(toResponseWithDetails(purchaseUseCase.updateStatus(id, status)));
    }

    private PurchaseResponse toResponseWithDetails(Purchase purchase) {
        PurchaseResponse r = new PurchaseResponse();
        r.setId(purchase.getId());
        r.setSupplierId(purchase.getSupplierId());
        r.setTotal(purchase.getTotal());
        r.setStatus(purchase.getStatus());
        r.setInvoiceNumber(purchase.getInvoiceNumber());
        r.setCreatedAt(purchase.getCreatedAt());
        r.setUpdatedAt(purchase.getUpdatedAt());
        r.setCreatedBy(purchase.getCreatedBy());

        List<PurchaseDetail> details = purchaseUseCase.findDetailsByPurchaseId(purchase.getId());
        r.setDetails(details.stream().map(this::toDetailResponse).collect(Collectors.toList()));
        return r;
    }

    private PurchaseDetailResponse toDetailResponse(PurchaseDetail detail) {
        PurchaseDetailResponse r = new PurchaseDetailResponse();
        r.setId(detail.getId());
        r.setPurchaseId(detail.getPurchaseId());
        r.setProductId(detail.getProductId());
        r.setQuantity(detail.getQuantity());
        r.setUnitPrice(detail.getUnitPrice());
        r.setSubtotal(detail.getSubtotal());
        return r;
    }

    private Purchase toDomain(PurchaseRequest request) {
        Purchase purchase = new Purchase();
        purchase.setSupplierId(request.getSupplierId());
        purchase.setInvoiceNumber(request.getInvoiceNumber());
        purchase.setCreatedBy(request.getCreatedBy());
        return purchase;
    }

    private List<PurchaseDetail> toDetailDomain(List<PurchaseDetailRequest> detailRequests) {
        return detailRequests.stream().map(d -> {
            PurchaseDetail detail = new PurchaseDetail();
            detail.setProductId(d.getProductId());
            detail.setQuantity(d.getQuantity());
            detail.setUnitPrice(d.getUnitPrice());
            return detail;
        }).collect(Collectors.toList());
    }
}
