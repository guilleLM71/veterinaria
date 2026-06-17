package com.vet.inventory.domain.port;

import com.vet.inventory.domain.model.InventoryMovement;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface InventoryMovementRepositoryPort {
    List<InventoryMovement> findAll();
    List<InventoryMovement> findByProductId(Long productId);
    InventoryMovement save(InventoryMovement movement);
    List<InventoryMovement> findByDateBetween(LocalDateTime start, LocalDateTime end);
}
