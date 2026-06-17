package com.vet.pet.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record PetRequest(
        @NotBlank String name,
        @NotNull Long speciesId,
        Long breedId,
        LocalDate birthDate,
        Double weight,
        String sex,
        Boolean sterilized,
        String photoUrl,
        @NotNull Long ownerId,
        String ownerName
) {}
