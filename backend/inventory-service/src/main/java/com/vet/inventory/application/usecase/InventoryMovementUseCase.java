package com.vet.inventory.application.usecase;

import com.vet.inventory.domain.model.InventoryMovement;
import com.vet.inventory.domain.model.Product;
import com.vet.inventory.domain.port.InventoryMovementRepositoryPort;
import com.vet.inventory.domain.port.ProductRepositoryPort;

import java.util.List;

public class InventoryMovementUseCase {
    private final InventoryMovementRepositoryPort movementRepository;
    private final ProductRepositoryPort productRepository;

    public InventoryMovementUseCase(InventoryMovementRepositoryPort movementRepository,
                                     ProductRepositoryPort productRepository) {
        this.movementRepository = movementRepository;
        this.productRepository = productRepository;
    }

    public List<InventoryMovement> findAll() {
        return movementRepository.findAll();
    }

    public List<InventoryMovement> findByProductId(Long productId) {
        return movementRepository.findByProductId(productId);
    }

    public InventoryMovement create(InventoryMovement movement) {
        Product product = productRepository.findById(movement.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + movement.getProductId()));

        movement.setPreviousStock(product.getStock());

        if ("IN".equalsIgnoreCase(movement.getType())) {
            product.setStock(product.getStock() + movement.getQuantity());
        } else if ("OUT".equalsIgnoreCase(movement.getType())) {
            if (product.getStock() < movement.getQuantity()) {
                throw new RuntimeException("Insufficient stock for product: " + product.getName());
            }
            product.setStock(product.getStock() - movement.getQuantity());
        } else if ("ADJUSTMENT".equalsIgnoreCase(movement.getType())) {
            product.setStock(product.getStock() + movement.getQuantity());
        } else {
            throw new RuntimeException("Invalid movement type: " + movement.getType());
        }

        movement.setNewStock(product.getStock());
        product.setUpdatedAt(java.time.LocalDateTime.now());
        productRepository.save(product);

        movement.setCreatedAt(java.time.LocalDateTime.now());
        return movementRepository.save(movement);
    }
}
