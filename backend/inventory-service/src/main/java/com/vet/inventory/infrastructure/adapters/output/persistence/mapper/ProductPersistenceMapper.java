package com.vet.inventory.infrastructure.adapters.output.persistence.mapper;

import com.vet.inventory.domain.model.Product;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.ProductEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

import java.util.List;

@Mapper(componentModel = "spring")
public interface ProductPersistenceMapper {

    @Mapping(target = "categoryName", ignore = true)
    @Mapping(target = "supplierName", ignore = true)
    Product toDomain(ProductEntity entity);

    ProductEntity toEntity(Product product);

    List<Product> toDomainList(List<ProductEntity> entities);
}
