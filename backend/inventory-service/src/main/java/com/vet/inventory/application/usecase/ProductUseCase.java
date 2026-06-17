package com.vet.inventory.application.usecase;

import com.vet.inventory.domain.model.Product;
import com.vet.inventory.domain.port.ProductRepositoryPort;

import java.time.LocalDate;
import java.util.List;

public class ProductUseCase {
    private final ProductRepositoryPort productRepository;

    public ProductUseCase(ProductRepositoryPort productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> findAll() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found with id: " + id));
    }

    public List<Product> findByCategoryId(Long categoryId) {
        return productRepository.findByCategoryId(categoryId);
    }

    public List<Product> findBySupplierId(Long supplierId) {
        return productRepository.findBySupplierId(supplierId);
    }

    public List<Product> findLowStock() {
        return productRepository.findLowStock();
    }

    public List<Product> findExpired() {
        return productRepository.findExpired();
    }

    public List<Product> searchByName(String name) {
        return productRepository.searchByName(name);
    }

    public Product create(Product product) {
        product.setActive(true);
        product.setCreatedAt(java.time.LocalDateTime.now());
        product.setUpdatedAt(java.time.LocalDateTime.now());
        return productRepository.save(product);
    }

    public Product update(Long id, Product product) {
        Product existing = findById(id);
        existing.setName(product.getName());
        existing.setDescription(product.getDescription());
        existing.setCategoryId(product.getCategoryId());
        existing.setSupplierId(product.getSupplierId());
        existing.setPrice(product.getPrice());
        existing.setCost(product.getCost());
        existing.setStock(product.getStock());
        existing.setMinStock(product.getMinStock());
        existing.setUnit(product.getUnit());
        existing.setBarcode(product.getBarcode());
        existing.setExpirationDate(product.getExpirationDate());
        existing.setLotNumber(product.getLotNumber());
        existing.setActive(product.isActive());
        existing.setUpdatedAt(java.time.LocalDateTime.now());
        return productRepository.save(existing);
    }

    public void delete(Long id) {
        Product existing = findById(id);
        existing.setActive(false);
        existing.setUpdatedAt(java.time.LocalDateTime.now());
        productRepository.save(existing);
    }
}
