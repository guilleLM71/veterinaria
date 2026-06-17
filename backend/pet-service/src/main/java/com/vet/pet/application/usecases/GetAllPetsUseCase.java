package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.domain.ports.output.PetRepositoryPort;
import java.util.List;

public class GetAllPetsUseCase {
    private final PetRepositoryPort petRepository;
    public GetAllPetsUseCase(PetRepositoryPort petRepository) { this.petRepository = petRepository; }
    public List<Pet> execute() { return petRepository.findAll(); }
}
