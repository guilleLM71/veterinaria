package com.vet.inventory.infrastructure.adapters.output.persistence.mapper;

import com.vet.inventory.domain.model.Category;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.CategoryEntity;
import org.mapstruct.Mapper;

import java.util.List;

@Mapper(componentModel = "spring")
public interface CategoryPersistenceMapper {
    Category toDomain(CategoryEntity entity);
    CategoryEntity toEntity(Category category);
    List<Category> toDomainList(List<CategoryEntity> entities);
}
