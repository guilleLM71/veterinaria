package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.domain.ports.output.PetRepositoryPort;
import java.util.List;

public class GetPetsByOwnerUseCase {
    private final PetRepositoryPort petRepository;
    public GetPetsByOwnerUseCase(PetRepositoryPort petRepository) { this.petRepository = petRepository; }
    public List<Pet> execute(Long ownerId) { return petRepository.findByOwnerId(ownerId); }
}
