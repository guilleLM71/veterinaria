package com.vet.inventory.infrastructure.adapters.input.rest;

import com.vet.inventory.application.dto.InventoryMovementRequest;
import com.vet.inventory.application.dto.InventoryMovementResponse;
import com.vet.inventory.application.usecase.InventoryMovementUseCase;
import com.vet.inventory.domain.model.InventoryMovement;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/v1/inventory")
public class InventoryMovementController {
    private final InventoryMovementUseCase movementUseCase;
    private final com.vet.inventory.infrastructure.adapters.output.persistence.ProductReferenceService productReferenceService;

    public InventoryMovementController(InventoryMovementUseCase movementUseCase,
                                       com.vet.inventory.infrastructure.adapters.output.persistence.ProductReferenceService productReferenceService) {
        this.movementUseCase = movementUseCase;
        this.productReferenceService = productReferenceService;
    }

    @GetMapping
    public ResponseEntity<List<InventoryMovementResponse>> getAll() {
        List<InventoryMovementResponse> response = movementUseCase.findAll().stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/product/{productId}")
    public ResponseEntity<List<InventoryMovementResponse>> getByProduct(@PathVariable Long productId) {
        List<InventoryMovementResponse> response = movementUseCase.findByProductId(productId).stream()
                .map(this::toResponse)
                .collect(Collectors.toList());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    public ResponseEntity<InventoryMovementResponse> create(@Valid @RequestBody InventoryMovementRequest request) {
        InventoryMovement movement = toDomain(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(movementUseCase.create(movement)));
    }

    private InventoryMovementResponse toResponse(InventoryMovement movement) {
        productReferenceService.enrichMovement(movement);
        InventoryMovementResponse r = new InventoryMovementResponse();
        r.setId(movement.getId());
        r.setProductId(movement.getProductId());
        r.setProductName(movement.getProductName());
        r.setType(movement.getType());
        r.setQuantity(movement.getQuantity());
        r.setPreviousStock(movement.getPreviousStock());
        r.setNewStock(movement.getNewStock());
        r.setReferenceType(movement.getReferenceType());
        r.setReferenceId(movement.getReferenceId());
        r.setNotes(movement.getNotes());
        r.setCreatedAt(movement.getCreatedAt());
        r.setCreatedBy(movement.getCreatedBy());
        return r;
    }

    private InventoryMovement toDomain(InventoryMovementRequest request) {
        InventoryMovement movement = new InventoryMovement();
        movement.setProductId(request.getProductId());
        movement.setType(request.getType());
        movement.setQuantity(request.getQuantity());
        movement.setReferenceType(request.getReferenceType());
        movement.setReferenceId(request.getReferenceId());
        movement.setNotes(request.getNotes());
        movement.setCreatedBy(request.getCreatedBy());
        return movement;
    }
}
