package com.vet.pet.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record PetResponse(
        Long id, String name, Long speciesId, String speciesName,
        Long breedId, String breedName, LocalDate birthDate,
        Double weight, String sex, Boolean sterilized,
        String photoUrl, Long ownerId, String ownerName,
        LocalDateTime createdAt, LocalDateTime updatedAt
) {}
