package com.vet.inventory.domain.port;

import com.vet.inventory.domain.model.Purchase;

import java.util.List;
import java.util.Optional;

public interface PurchaseRepositoryPort {
    List<Purchase> findAll();
    Optional<Purchase> findById(Long id);
    List<Purchase> findBySupplierId(Long supplierId);
    List<Purchase> findByStatus(String status);
    Purchase save(Purchase purchase);
}
