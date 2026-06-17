package com.vet.pet.application.usecases;

import com.vet.pet.domain.model.Pet;
import com.vet.pet.domain.ports.output.PetRepositoryPort;
import java.util.NoSuchElementException;

public class UpdatePetUseCase {
    private final PetRepositoryPort petRepository;
    public UpdatePetUseCase(PetRepositoryPort petRepository) { this.petRepository = petRepository; }
    public Pet execute(Long id, Pet pet) {
        Pet existing = petRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Pet not found with id: " + id));
        existing.setName(pet.getName());
        existing.setSpeciesId(pet.getSpeciesId());
        existing.setBreedId(pet.getBreedId());
        existing.setBirthDate(pet.getBirthDate());
        existing.setWeight(pet.getWeight());
        existing.setSex(pet.getSex());
        existing.setSterilized(pet.getSterilized());
        existing.setPhotoUrl(pet.getPhotoUrl());
        existing.setOwnerId(pet.getOwnerId());
        return petRepository.save(existing);
    }
}
