package com.vet.user.infrastructure.adapters.output.persistence.repository;

import com.vet.user.infrastructure.adapters.output.persistence.entity.CatalogEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CatalogRepository extends JpaRepository<CatalogEntity, Long> {
    List<CatalogEntity> findByTypeAndActiveTrue(String type);
}
