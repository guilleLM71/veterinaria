package com.vet.user.application.dto;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        String firstName,
        String lastName,
        String phone,
        String sex,
        boolean enabled,
        String role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {}
