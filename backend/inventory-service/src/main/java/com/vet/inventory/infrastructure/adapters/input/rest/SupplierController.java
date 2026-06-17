package com.vet.inventory.infrastructure.adapters.input.rest;

import com.vet.inventory.application.dto.SupplierRequest;
import com.vet.inventory.application.dto.SupplierResponse;
import com.vet.inventory.application.usecase.SupplierUseCase;
import com.vet.inventory.domain.model.Supplier;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/suppliers")
public class SupplierController {
    private final SupplierUseCase supplierUseCase;

    public SupplierController(SupplierUseCase supplierUseCase) {
        this.supplierUseCase = supplierUseCase;
    }

    @GetMapping
    public ResponseEntity<List<SupplierResponse>> getAll() {
        List<SupplierResponse> response = supplierUseCase.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SupplierResponse> getById(@PathVariable Long id) {
        return ResponseEntity.ok(toResponse(supplierUseCase.findById(id)));
    }

    @PostMapping
    public ResponseEntity<SupplierResponse> create(@Valid @RequestBody SupplierRequest request) {
        Supplier supplier = toDomain(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(supplierUseCase.create(supplier)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SupplierResponse> update(@PathVariable Long id, @Valid @RequestBody SupplierRequest request) {
        Supplier supplier = toDomain(request);
        return ResponseEntity.ok(toResponse(supplierUseCase.update(id, supplier)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        supplierUseCase.delete(id);
        return ResponseEntity.noContent().build();
    }

    private SupplierResponse toResponse(Supplier supplier) {
        SupplierResponse r = new SupplierResponse();
        r.setId(supplier.getId());
        r.setName(supplier.getName());
        r.setContactName(supplier.getContactName());
        r.setPhone(supplier.getPhone());
        r.setEmail(supplier.getEmail());
        r.setAddress(supplier.getAddress());
        r.setCreatedAt(supplier.getCreatedAt());
        r.setUpdatedAt(supplier.getUpdatedAt());
        return r;
    }

    private Supplier toDomain(SupplierRequest request) {
        Supplier supplier = new Supplier();
        supplier.setName(request.getName());
        supplier.setContactName(request.getContactName());
        supplier.setPhone(request.getPhone());
        supplier.setEmail(request.getEmail());
        supplier.setAddress(request.getAddress());
        return supplier;
    }
}
