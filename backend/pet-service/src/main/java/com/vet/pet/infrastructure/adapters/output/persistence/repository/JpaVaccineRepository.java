package com.vet.pet.infrastructure.adapters.output.persistence.repository;

import com.vet.pet.infrastructure.adapters.output.persistence.entity.VaccineEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface JpaVaccineRepository extends JpaRepository<VaccineEntity, Long> {
    List<VaccineEntity> findByPetId(Long petId);
    @Query("SELECT v FROM VaccineEntity v WHERE v.nextDoseDate <= CURRENT_DATE")
    List<VaccineEntity> findPendingNextDose();
}
