package com.vet.pet.domain.ports.output;

import com.vet.pet.domain.model.MedicalRecord;
import java.util.List;
import java.util.Optional;

public interface MedicalRecordRepositoryPort {
    List<MedicalRecord> findByPetId(Long petId);
    Optional<MedicalRecord> findById(Long id);
    MedicalRecord save(MedicalRecord record);
}
