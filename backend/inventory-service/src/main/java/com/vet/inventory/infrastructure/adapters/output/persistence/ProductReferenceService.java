package com.vet.inventory.infrastructure.adapters.output.persistence;

import com.vet.inventory.domain.model.InventoryMovement;
import com.vet.inventory.domain.model.Product;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.CategoryJpaRepository;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.ProductJpaRepository;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.SupplierJpaRepository;
import org.springframework.stereotype.Service;

@Service
public class ProductReferenceService {

    private final CategoryJpaRepository categoryRepository;
    private final SupplierJpaRepository supplierRepository;
    private final ProductJpaRepository productRepository;

    public ProductReferenceService(CategoryJpaRepository categoryRepository,
                                   SupplierJpaRepository supplierRepository,
                                   ProductJpaRepository productRepository) {
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    public void enrichProduct(Product product) {
        if (product == null) return;
        if (product.getCategoryId() != null) {
            categoryRepository.findById(product.getCategoryId())
                    .ifPresent(c -> product.setCategoryName(c.getName()));
        }
        if (product.getSupplierId() != null) {
            supplierRepository.findById(product.getSupplierId())
                    .ifPresent(s -> product.setSupplierName(s.getName()));
        }
    }

    public void enrichMovement(InventoryMovement movement) {
        if (movement == null || movement.getProductId() == null) return;
        productRepository.findById(movement.getProductId())
                .ifPresent(p -> movement.setProductName(p.getName()));
    }
}
