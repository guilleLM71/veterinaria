package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.domain.ports.output.PetRepositoryPort;
import java.util.NoSuchElementException;

public class GetPetByIdUseCase {
    private final PetRepositoryPort petRepository;
    public GetPetByIdUseCase(PetRepositoryPort petRepository) { this.petRepository = petRepository; }
    public Pet execute(Long id) {
        return petRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Pet not found with id: " + id));
    }
}
