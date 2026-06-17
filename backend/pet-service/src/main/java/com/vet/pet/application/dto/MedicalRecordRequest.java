package com.vet.pet.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MedicalRecordRequest(
        @NotNull Long petId,
        @NotNull Long veterinarianId,
        Long appointmentId,
        @NotBlank String diagnosis,
        String treatment,
        String observations
) {}
