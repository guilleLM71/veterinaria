package com.vet.pet.infrastructure.adapters.output.persistence.repository;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.BreedEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface JpaBreedRepository extends JpaRepository<BreedEntity, Long> {
    List<BreedEntity> findBySpeciesId(Long speciesId);
}
