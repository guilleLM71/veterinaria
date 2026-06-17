package com.vet.pet.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;

public record VaccineRequest(
        @NotNull Long petId,
        @NotBlank String name,
        @NotNull LocalDate applicationDate,
        LocalDate nextDoseDate,
        String lotNumber,
        Long veterinarianId,
        String notes
) {}
