package com.vet.pet.infrastructure.adapters.input.rest;

import com.vet.pet.application.dto.PetRequest;
import com.vet.pet.application.dto.PetResponse;
import com.vet.pet.application.usecases.*;
import com.vet.pet.domain.model.Pet;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/pets")
public class PetController {
    private final GetAllPetsUseCase getAllPetsUseCase;
    private final GetPetByIdUseCase getPetByIdUseCase;
    private final CreatePetUseCase createPetUseCase;
    private final UpdatePetUseCase updatePetUseCase;
    private final DeletePetUseCase deletePetUseCase;
    private final GetPetsByOwnerUseCase getPetsByOwnerUseCase;
    private final com.vet.pet.infrastructure.adapters.output.persistence.ReferenceDataService referenceDataService;

    public PetController(GetAllPetsUseCase getAllPetsUseCase, GetPetByIdUseCase getPetByIdUseCase,
                         CreatePetUseCase createPetUseCase, UpdatePetUseCase updatePetUseCase,
                         DeletePetUseCase deletePetUseCase, GetPetsByOwnerUseCase getPetsByOwnerUseCase,
                         com.vet.pet.infrastructure.adapters.output.persistence.ReferenceDataService referenceDataService) {
        this.getAllPetsUseCase = getAllPetsUseCase;
        this.getPetByIdUseCase = getPetByIdUseCase;
        this.createPetUseCase = createPetUseCase;
        this.updatePetUseCase = updatePetUseCase;
        this.deletePetUseCase = deletePetUseCase;
        this.getPetsByOwnerUseCase = getPetsByOwnerUseCase;
        this.referenceDataService = referenceDataService;
    }

    @GetMapping
    public ResponseEntity<List<PetResponse>> findAll() {
        List<Pet> pets = getAllPetsUseCase.execute();
        return ResponseEntity.ok(pets.stream().map(this::toResponse).toList());
    }

    @GetMapping("/{id}")
    public ResponseEntity<PetResponse> findById(@PathVariable Long id) {
        Pet pet = getPetByIdUseCase.execute(id);
        return ResponseEntity.ok(toResponse(pet));
    }

    @GetMapping("/owner/{ownerId}")
    public ResponseEntity<List<PetResponse>> findByOwner(@PathVariable Long ownerId) {
        List<Pet> pets = getPetsByOwnerUseCase.execute(ownerId);
        return ResponseEntity.ok(pets.stream().map(this::toResponse).toList());
    }

    @PostMapping
    public ResponseEntity<PetResponse> create(@Valid @RequestBody PetRequest request) {
        Pet pet = mapToDomain(request);
        Pet created = createPetUseCase.execute(pet);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    public ResponseEntity<PetResponse> update(@PathVariable Long id, @RequestBody PetRequest request) {
        Pet pet = mapToDomain(request);
        Pet updated = updatePetUseCase.execute(id, pet);
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deletePetUseCase.execute(id);
        return ResponseEntity.noContent().build();
    }

    private Pet mapToDomain(PetRequest request) {
        Pet pet = new Pet();
        pet.setName(request.name());
        pet.setSpeciesId(request.speciesId());
        pet.setBreedId(request.breedId());
        pet.setBirthDate(request.birthDate());
        pet.setWeight(request.weight());
        pet.setSex(request.sex());
        pet.setSterilized(request.sterilized());
        pet.setPhotoUrl(request.photoUrl());
        pet.setOwnerId(request.ownerId());
        pet.setOwnerName(request.ownerName());
        return pet;
    }

    private PetResponse toResponse(Pet pet) {
        referenceDataService.enrichPet(pet);
        return new PetResponse(pet.getId(), pet.getName(), pet.getSpeciesId(), pet.getSpeciesName(),
                pet.getBreedId(), pet.getBreedName(), pet.getBirthDate(), pet.getWeight(),
                pet.getSex(), pet.getSterilized(), pet.getPhotoUrl(), pet.getOwnerId(),
                pet.getOwnerName(), pet.getCreatedAt(), pet.getUpdatedAt());
    }
}
