package com.vet.pet.infrastructure.adapters.output.persistence.repository;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.MedicalRecordEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface JpaMedicalRecordRepository extends JpaRepository<MedicalRecordEntity, Long> {
    List<MedicalRecordEntity> findByPetId(Long petId);
}
