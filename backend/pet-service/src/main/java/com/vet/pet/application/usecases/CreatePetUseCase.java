package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.domain.ports.output.PetRepositoryPort;

public class CreatePetUseCase {
    private final PetRepositoryPort petRepository;
    public CreatePetUseCase(PetRepositoryPort petRepository) { this.petRepository = petRepository; }
    public Pet execute(Pet pet) { return petRepository.save(pet); }
}
