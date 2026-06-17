package com.vet.pet.domain.ports.output;

import com.vet.pet.domain.model.Pet;
import java.util.List;
import java.util.Optional;

public interface PetRepositoryPort {
    List<Pet> findAll();
    Optional<Pet> findById(Long id);
    List<Pet> findByOwnerId(Long ownerId);
    Pet save(Pet pet);
    void deleteById(Long id);
    long count();
}
