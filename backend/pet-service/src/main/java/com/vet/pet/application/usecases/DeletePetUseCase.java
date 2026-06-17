package com.vet.pet.application.usecases;

import com.vet.pet.domain.ports.output.PetRepositoryPort;

public class DeletePetUseCase {
    private final PetRepositoryPort petRepository;
    public DeletePetUseCase(PetRepositoryPort petRepository) { this.petRepository = petRepository; }
    public void execute(Long id) { petRepository.deleteById(id); }
}
