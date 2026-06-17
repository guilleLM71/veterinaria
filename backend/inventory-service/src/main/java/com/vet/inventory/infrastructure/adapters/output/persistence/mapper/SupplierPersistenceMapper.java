package com.vet.inventory.infrastructure.adapters.output.persistence.mapper;

import com.vet.inventory.domain.model.Supplier;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.SupplierEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface SupplierPersistenceMapper {
    Supplier toDomain(SupplierEntity entity);
    SupplierEntity toEntity(Supplier supplier);
    List<Supplier> toDomainList(List<SupplierEntity> entities);
}
