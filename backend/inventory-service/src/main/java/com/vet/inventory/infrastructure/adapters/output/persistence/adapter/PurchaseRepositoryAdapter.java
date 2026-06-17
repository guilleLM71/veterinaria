package com.vet.inventory.infrastructure.adapters.output.persistence.adapter;

import com.vet.inventory.domain.model.Purchase;
import com.vet.inventory.domain.port.PurchaseRepositoryPort;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.PurchaseEntity;
import com.vet.inventory.infrastructure.adapters.output.persistence.mapper.PurchasePersistenceMapper;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.PurchaseJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class PurchaseRepositoryAdapter implements PurchaseRepositoryPort {
    private final PurchaseJpaRepository jpaRepository;
    private final PurchasePersistenceMapper mapper;

    public PurchaseRepositoryAdapter(PurchaseJpaRepository jpaRepository, PurchasePersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Purchase> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public Optional<Purchase> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Purchase> findBySupplierId(Long supplierId) {
        return mapper.toDomainList(jpaRepository.findBySupplierId(supplierId));
    }

    @Override
    public List<Purchase> findByStatus(String status) {
        return mapper.toDomainList(jpaRepository.findByStatus(status));
    }

    @Override
    public Purchase save(Purchase purchase) {
        PurchaseEntity entity = mapper.toEntity(purchase);
        return mapper.toDomain(jpaRepository.save(entity));
    }
}
