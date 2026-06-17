package com.vet.inventory.domain.port;

import com.vet.inventory.domain.model.Supplier;

import java.util.List;
import java.util.Optional;

public interface SupplierRepositoryPort {
    List<Supplier> findAll();
    Optional<Supplier> findById(Long id);
    Supplier save(Supplier supplier);
    void deleteById(Long id);
}
