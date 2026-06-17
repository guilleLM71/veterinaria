package com.vet.inventory.infrastructure.adapters.output.persistence.adapter;

import com.vet.inventory.domain.model.InventoryMovement;
import com.vet.inventory.domain.port.InventoryMovementRepositoryPort;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.InventoryMovementEntity;
import com.vet.inventory.infrastructure.adapters.output.persistence.mapper.InventoryMovementPersistenceMapper;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.InventoryMovementJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class InventoryMovementRepositoryAdapter implements InventoryMovementRepositoryPort {
    private final InventoryMovementJpaRepository jpaRepository;
    private final InventoryMovementPersistenceMapper mapper;

    public InventoryMovementRepositoryAdapter(InventoryMovementJpaRepository jpaRepository,
                                               InventoryMovementPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<InventoryMovement> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public List<InventoryMovement> findByProductId(Long productId) {
        return mapper.toDomainList(jpaRepository.findByProductId(productId));
    }

    @Override
    public InventoryMovement save(InventoryMovement movement) {
        InventoryMovementEntity entity = mapper.toEntity(movement);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public List<InventoryMovement> findByDateBetween(LocalDateTime start, LocalDateTime end) {
        return mapper.toDomainList(jpaRepository.findByCreatedAtBetween(start, end));
    }
}
