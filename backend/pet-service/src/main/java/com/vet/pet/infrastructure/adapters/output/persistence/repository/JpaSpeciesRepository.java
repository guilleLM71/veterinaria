package com.vet.pet.infrastructure.adapters.output.persistence.repository;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.SpeciesEntity;
import org.springframework.data.jpa.repository.JpaRepository;

public interface JpaSpeciesRepository extends JpaRepository<SpeciesEntity, Long> {
}
