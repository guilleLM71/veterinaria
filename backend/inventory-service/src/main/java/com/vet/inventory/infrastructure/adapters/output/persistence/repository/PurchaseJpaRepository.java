package com.vet.inventory.infrastructure.adapters.output.persistence.repository;

import com.vet.inventory.infrastructure.adapters.output.persistence.entity.PurchaseEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseJpaRepository extends JpaRepository<PurchaseEntity, Long> {
    List<PurchaseEntity> findBySupplierId(Long supplierId);
    List<PurchaseEntity> findByStatus(String status);
}
