package com.vet.inventory.infrastructure.adapters.output.persistence.repository;

import com.vet.inventory.infrastructure.adapters.output.persistence.entity.CategoryEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CategoryJpaRepository extends JpaRepository<CategoryEntity, Long> {
}
