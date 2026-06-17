package com.vet.pet.application.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record AppointmentResponse(
        Long id, Long petId, String petName, Long veterinarianId,
        String veterinarianName, LocalDate appointmentDate, LocalTime appointmentTime,
        String reason, String status, String notes,
        LocalDateTime createdAt, LocalDateTime updatedAt
) {}
