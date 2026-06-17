package com.vet.inventory.infrastructure.adapters.output.persistence.mapper;

import com.vet.inventory.domain.model.Purchase;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.PurchaseEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PurchasePersistenceMapper {
    Purchase toDomain(PurchaseEntity entity);
    PurchaseEntity toEntity(Purchase purchase);
    List<Purchase> toDomainList(List<PurchaseEntity> entities);
}
