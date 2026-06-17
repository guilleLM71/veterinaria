package com.vet.inventory.infrastructure.adapters.output.persistence.adapter;

import com.vet.inventory.domain.model.Product;
import com.vet.inventory.domain.port.ProductRepositoryPort;
import com.vet.inventory.infrastructure.adapters.output.persistence.entity.ProductEntity;
import com.vet.inventory.infrastructure.adapters.output.persistence.mapper.ProductPersistenceMapper;
import com.vet.inventory.infrastructure.adapters.output.persistence.repository.ProductJpaRepository;
import org.springframework.stereotype.Component;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Component
public class ProductRepositoryAdapter implements ProductRepositoryPort {
    private final ProductJpaRepository jpaRepository;
    private final ProductPersistenceMapper mapper;

    public ProductRepositoryAdapter(ProductJpaRepository jpaRepository, ProductPersistenceMapper mapper) {
        this.jpaRepository = jpaRepository;
        this.mapper = mapper;
    }

    @Override
    public List<Product> findAll() {
        return mapper.toDomainList(jpaRepository.findAll());
    }

    @Override
    public Optional<Product> findById(Long id) {
        return jpaRepository.findById(id).map(mapper::toDomain);
    }

    @Override
    public List<Product> findByCategoryId(Long categoryId) {
        return mapper.toDomainList(jpaRepository.findByCategoryId(categoryId));
    }

    @Override
    public List<Product> findBySupplierId(Long supplierId) {
        return mapper.toDomainList(jpaRepository.findBySupplierId(supplierId));
    }

    @Override
    public List<Product> findLowStock() {
        return mapper.toDomainList(jpaRepository.findLowStock());
    }

    @Override
    public List<Product> findExpired() {
        return mapper.toDomainList(jpaRepository.findExpired(LocalDate.now()));
    }

    @Override
    public List<Product> searchByName(String name) {
        return mapper.toDomainList(jpaRepository.searchByName(name));
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = mapper.toEntity(product);
        return mapper.toDomain(jpaRepository.save(entity));
    }

    @Override
    public void deleteById(Long id) {
        jpaRepository.deleteById(id);
    }

    @Override
    public long count() {
        return jpaRepository.count();
    }
}
