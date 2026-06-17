package com.vet.inventory.application.usecase;

import com.vet.inventory.domain.model.InventoryMovement;
import com.vet.inventory.domain.model.Product;
import com.vet.inventory.domain.model.Purchase;
import com.vet.inventory.domain.model.PurchaseDetail;
import com.vet.inventory.domain.port.InventoryMovementRepositoryPort;
import com.vet.inventory.domain.port.ProductRepositoryPort;
import com.vet.inventory.domain.port.PurchaseDetailRepositoryPort;
import com.vet.inventory.domain.port.PurchaseRepositoryPort;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PurchaseUseCase {
    private final PurchaseRepositoryPort purchaseRepository;
    private final PurchaseDetailRepositoryPort purchaseDetailRepository;
    private final ProductRepositoryPort productRepository;
    private final InventoryMovementRepositoryPort movementRepository;

    public PurchaseUseCase(PurchaseRepositoryPort purchaseRepository,
                            PurchaseDetailRepositoryPort purchaseDetailRepository,
                            ProductRepositoryPort productRepository,
                            InventoryMovementRepositoryPort movementRepository) {
        this.purchaseRepository = purchaseRepository;
        this.purchaseDetailRepository = purchaseDetailRepository;
        this.productRepository = productRepository;
        this.movementRepository = movementRepository;
    }

    public List<Purchase> findAll() {
        return purchaseRepository.findAll();
    }

    public Purchase findById(Long id) {
        return purchaseRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase not found with id: " + id));
    }

    public Purchase create(Purchase purchase, List<PurchaseDetail> details) {
        BigDecimal total = BigDecimal.ZERO;
        List<PurchaseDetail> savedDetails = new ArrayList<>();

        purchase.setStatus("PENDING");
        purchase.setCreatedAt(java.time.LocalDateTime.now());
        purchase.setUpdatedAt(java.time.LocalDateTime.now());
        Purchase savedPurchase = purchaseRepository.save(purchase);

        for (PurchaseDetail detail : details) {
            BigDecimal subtotal = detail.getUnitPrice()
                    .multiply(BigDecimal.valueOf(detail.getQuantity()));
            total = total.add(subtotal);

            detail.setPurchaseId(savedPurchase.getId());
            detail.setSubtotal(subtotal);
            PurchaseDetail savedDetail = purchaseDetailRepository.save(detail);
            savedDetails.add(savedDetail);

            Product product = productRepository.findById(detail.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + detail.getProductId()));
            product.setStock(product.getStock() + detail.getQuantity());
            product.setUpdatedAt(java.time.LocalDateTime.now());
            productRepository.save(product);

            InventoryMovement movement = new InventoryMovement();
            movement.setProductId(detail.getProductId());
            movement.setType("IN");
            movement.setQuantity(detail.getQuantity());
            movement.setReferenceType("PURCHASE");
            movement.setReferenceId(savedPurchase.getId());
            movement.setNotes("Purchase #" + savedPurchase.getId());
            movement.setCreatedBy(purchase.getCreatedBy());
            movement.setCreatedAt(java.time.LocalDateTime.now());
            movementRepository.save(movement);
        }

        savedPurchase.setTotal(total);
        savedPurchase.setUpdatedAt(java.time.LocalDateTime.now());
        return purchaseRepository.save(savedPurchase);
    }

    public Purchase updateStatus(Long id, String status) {
        Purchase purchase = findById(id);
        purchase.setStatus(status);
        purchase.setUpdatedAt(java.time.LocalDateTime.now());
        return purchaseRepository.save(purchase);
    }

    public List<PurchaseDetail> findDetailsByPurchaseId(Long purchaseId) {
        return purchaseDetailRepository.findByPurchaseId(purchaseId);
    }
}
