package com.vet.inventory.domain.port;

import com.vet.inventory.domain.model.Product;

import java.util.List;
import java.util.Optional;

public interface ProductRepositoryPort {
    List<Product> findAll();
    Optional<Product> findById(Long id);
    List<Product> findByCategoryId(Long categoryId);
    List<Product> findBySupplierId(Long supplierId);
    List<Product> findLowStock();
    List<Product> findExpired();
    List<Product> searchByName(String name);
    Product save(Product product);
    void deleteById(Long id);
    long count();
}
