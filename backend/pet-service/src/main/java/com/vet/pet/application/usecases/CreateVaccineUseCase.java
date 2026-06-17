package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Vaccine;
import com.vet.pet.domain.ports.output.VaccineRepositoryPort;

public class CreateVaccineUseCase {
    private final VaccineRepositoryPort vaccineRepository;
    public CreateVaccineUseCase(VaccineRepositoryPort vaccineRepository) { this.vaccineRepository = vaccineRepository; }
    public Vaccine execute(Vaccine vaccine) { return vaccineRepository.save(vaccine); }
}
