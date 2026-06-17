package com.vet.inventory.infrastructure.adapters.output.persistence.adapter;

import com.vet.inventory.domain.model.Category;
import com.vet.inventory.domain.port.CategoryRepositoryPort;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.CategoryEntity;
import com.vet.inventory.infrastructure.adapters.output.persistence.mapper.CategoryPersistenceMapper;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.CategoryJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class CategoryRepositoryAdapter implements CategoryRepositoryPort {
    private final CategoryJpaRepository jpaRepository;
    private final CategoryPersistenceMapper mapper;

    public CategoryRepositoryAdapter(CategoryJpaRepository jpaRepository, CategoryPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Category> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public Optional<Category> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public Category save(Category category) {
        CategoryEntity entity = mapper.toEntity(category);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }
}
