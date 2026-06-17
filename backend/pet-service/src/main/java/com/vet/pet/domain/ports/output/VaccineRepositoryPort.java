package com.vet.pet.domain.ports.output;

import com.vet.pet.domain.model.Vaccine;
import java.util.List;
import java.util.Optional;

public interface VaccineRepositoryPort {
    List<Vaccine> findAll();
    List<Vaccine> findByPetId(Long petId);
    Optional<Vaccine> findById(Long id);
    Vaccine save(Vaccine vaccine);
    List<Vaccine> findPendingNextDose();
    long count();
}
