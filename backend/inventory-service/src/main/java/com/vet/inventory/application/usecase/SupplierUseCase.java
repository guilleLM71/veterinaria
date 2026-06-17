package com.vet.inventory.application.usecase;

import com.vet.inventory.domain.model.Supplier;
import com.vet.inventory.domain.port.SupplierRepositoryPort;

import java.util.List;

public class SupplierUseCase {
    private final SupplierRepositoryPort supplierRepository;

    public SupplierUseCase(SupplierRepositoryPort supplierRepository) {
        this.supplierRepository = supplierRepository;
    }

    public List<Supplier> findAll() {
        return supplierRepository.findAll();
    }

    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Supplier not found with id: " + id));
    }

    public Supplier create(Supplier supplier) {
        supplier.setCreatedAt(java.time.LocalDateTime.now());
        supplier.setUpdatedAt(java.time.LocalDateTime.now());
        return supplierRepository.save(supplier);
    }

    public Supplier update(Long id, Supplier supplier) {
        Supplier existing = findById(id);
        existing.setName(supplier.getName());
        existing.setContactName(supplier.getContactName());
        existing.setPhone(supplier.getPhone());
        existing.setEmail(supplier.getEmail());
        existing.setAddress(supplier.getAddress());
        existing.setUpdatedAt(java.time.LocalDateTime.now());
        return supplierRepository.save(existing);
    }

    public void delete(Long id) {
        findById(id);
        supplierRepository.deleteById(id);
    }
}
