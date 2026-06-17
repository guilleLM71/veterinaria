package com.vet.inventory.infrastructure.adapters.output.persistence.repository;

import com.vet.inventory.infrastructure.adapters.output.persistence.entity.PurchaseDetailEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PurchaseDetailJpaRepository extends JpaRepository<PurchaseDetailEntity, Long> {
    List<PurchaseDetailEntity> findByPurchaseId(Long purchaseId);
}
