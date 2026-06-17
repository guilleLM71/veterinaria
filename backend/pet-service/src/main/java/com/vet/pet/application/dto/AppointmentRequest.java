package com.vet.pet.application.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalTime;

public record AppointmentRequest(
        @NotNull Long petId,
        String petName,
        @NotNull Long veterinarianId,
        String veterinarianName,
        @NotNull LocalDate appointmentDate,
        @NotNull LocalTime appointmentTime,
        @NotBlank String reason,
        String status,
        String notes
) {}
