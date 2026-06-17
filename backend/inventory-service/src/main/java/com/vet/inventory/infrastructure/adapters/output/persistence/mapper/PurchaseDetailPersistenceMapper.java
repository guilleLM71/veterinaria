package com.vet.inventory.infrastructure.adapters.output.persistence.mapper;

import com.vet.inventory.domain.model.PurchaseDetail;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.PurchaseDetailEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface PurchaseDetailPersistenceMapper {
    PurchaseDetail toDomain(PurchaseDetailEntity entity);
    PurchaseDetailEntity toEntity(PurchaseDetail detail);
    List<PurchaseDetail> toDomainList(List<PurchaseDetailEntity> entities);
}
