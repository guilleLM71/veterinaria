package com.vet.inventory.infrastructure.adapters.output.persistence.repository;

import com.vet.inventory.infrastructure.adapters.output.persistence.entity.InventoryMovementEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface InventoryMovementJpaRepository extends JpaRepository<InventoryMovementEntity, Long> {
    List<InventoryMovementEntity> findByProductId(Long productId);
    List<InventoryMovementEntity> findByCreatedAtBetween(LocalDateTime start, LocalDateTime end);
}
