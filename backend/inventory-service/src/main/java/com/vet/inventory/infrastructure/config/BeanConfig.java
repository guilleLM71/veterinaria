package com.vet.inventory.infrastructure.config;

import com.vet.inventory.application.usecase.*;
import com.vet.inventory.domain.port.*;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public ProductUseCase productUseCase(ProductRepositoryPort productRepositoryPort) {
        return new ProductUseCase(productRepositoryPort);
    }

    @Bean
    public CategoryUseCase categoryUseCase(CategoryRepositoryPort categoryRepositoryPort) {
        return new CategoryUseCase(categoryRepositoryPort);
    }

    @Bean
    public SupplierUseCase supplierUseCase(SupplierRepositoryPort supplierRepositoryPort) {
        return new SupplierUseCase(supplierRepositoryPort);
    }

    @Bean
    public InventoryMovementUseCase inventoryMovementUseCase(
            InventoryMovementRepositoryPort movementRepositoryPort,
            ProductRepositoryPort productRepositoryPort) {
        return new InventoryMovementUseCase(movementRepositoryPort, productRepositoryPort);
    }

    @Bean
    public PurchaseUseCase purchaseUseCase(
            PurchaseRepositoryPort purchaseRepositoryPort,
            PurchaseDetailRepositoryPort purchaseDetailRepositoryPort,
            ProductRepositoryPort productRepositoryPort,
            InventoryMovementRepositoryPort movementRepositoryPort) {
        return new PurchaseUseCase(purchaseRepositoryPort, purchaseDetailRepositoryPort,
                productRepositoryPort, movementRepositoryPort);
    }
}
