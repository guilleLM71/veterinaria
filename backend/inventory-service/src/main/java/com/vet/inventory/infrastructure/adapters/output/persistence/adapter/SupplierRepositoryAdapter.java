package com.vet.inventory.infrastructure.adapters.output.persistence.adapter;

import com.vet.inventory.domain.model.Supplier;
import com.vet.inventory.domain.port.SupplierRepositoryPort;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.SupplierEntity;
import com.vet.inventory.infrastructure.adapters.output.persistence.mapper.SupplierPersistenceMapper;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.SupplierJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class SupplierRepositoryAdapter implements SupplierRepositoryPort {
    private final SupplierJpaRepository jpaRepository;
    private final SupplierPersistenceMapper mapper;

    public SupplierRepositoryAdapter(SupplierJpaRepository jpaRepository, SupplierPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Supplier> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public Optional<Supplier> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Supplier save(Supplier supplier) {
        SupplierEntity entity = mapper.toEntity(supplier);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
