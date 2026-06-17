package com.vet.inventory.application.usecase;

import com.vet.inventory.domain.model.Category;
import com.vet.inventory.domain.port.CategoryRepositoryPort;

import java.util.List;

public class CategoryUseCase {
    private final CategoryRepositoryPort categoryRepository;

    public CategoryUseCase(CategoryRepositoryPort categoryRepository) {
        this.categoryRepository = categoryRepository;
    }

    public List<Category> findAll() {
        return categoryRepository.findAll();
    }

    public Category findById(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Category not found with id: " + id));
    }

    public Category create(Category category) {
        category.setCreatedAt(java.time.LocalDateTime.now());
        category.setUpdatedAt(java.time.LocalDateTime.now());
        return categoryRepository.save(category);
    }

    public Category update(Long id, Category category) {
        Category existing = findById(id);
        existing.setName(category.getName());
        existing.setDescription(category.getDescription());
        existing.setUpdatedAt(java.time.LocalDateTime.now());
        return categoryRepository.save(existing);
    }

    public void delete(Long id) {
        findById(id);
        categoryRepository.deleteById(id);
    }
}
