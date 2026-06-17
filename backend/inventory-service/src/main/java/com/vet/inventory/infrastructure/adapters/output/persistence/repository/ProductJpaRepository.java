package com.vet.inventory.infrastructure.adapters.output.persistence.repository;

import com.vet.inventory.infrastructure.adapters.output.persistence.entity.ProductEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface ProductJpaRepository extends JpaRepository<ProductEntity, Long> {
    List<ProductEntity> findByCategoryId(Long categoryId);
    List<ProductEntity> findBySupplierId(Long supplierId);

    @Query("SELECT p FROM ProductEntity p WHERE p.stock < p.minStock AND p.active = true")
    List<ProductEntity> findLowStock();

    @Query("SELECT p FROM ProductEntity p WHERE p.expirationDate < :today AND p.active = true")
    List<ProductEntity> findExpired(@Param("today") LocalDate today);

    @Query("SELECT p FROM ProductEntity p WHERE LOWER(p.name) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<ProductEntity> searchByName(@Param("name") String name);
}
