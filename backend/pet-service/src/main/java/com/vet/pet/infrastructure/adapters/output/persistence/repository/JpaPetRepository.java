package com.vet.pet.infrastructure.adapters.output.persistence.repository;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.PetEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaPetRepository extends JpaRepository<PetEntity, Long> {
    List<PetEntity> findByOwnerId(Long ownerId);
}
