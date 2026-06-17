package com.vet.inventory.infrastructure.adapters.output.persistence.mapper;

import com.vet.inventory.domain.model.InventoryMovement;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.InventoryMovementEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface InventoryMovementPersistenceMapper {
    InventoryMovement toDomain(InventoryMovementEntity entity);
    InventoryMovementEntity toEntity(InventoryMovement movement);
    List<InventoryMovement> toDomainList(List<InventoryMovementEntity> entities);
}
