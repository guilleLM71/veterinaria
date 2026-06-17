package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Vaccine;
import com.vet.pet.domain.ports.output.VaccineRepositoryPort;
import java.util.List;

public class GetVaccinesByPetUseCase {
    private final VaccineRepositoryPort vaccineRepository;
    public GetVaccinesByPetUseCase(VaccineRepositoryPort vaccineRepository) { this.vaccineRepository = vaccineRepository; }
    public List<Vaccine> execute(Long petId) { return vaccineRepository.findByPetId(petId); }
}
