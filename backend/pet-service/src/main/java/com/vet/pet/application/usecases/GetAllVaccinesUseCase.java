package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Vaccine;
import com.vet.pet.domain.ports.output.VaccineRepositoryPort;
import java.util.List;

public class GetAllVaccinesUseCase {
    private final VaccineRepositoryPort vaccineRepository;
    public GetAllVaccinesUseCase(VaccineRepositoryPort vaccineRepository) { this.vaccineRepository = vaccineRepository; }
    public List<Vaccine> execute() { return vaccineRepository.findAll(); }
}
