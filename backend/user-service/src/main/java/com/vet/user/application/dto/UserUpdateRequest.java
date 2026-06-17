package com.vet.user.application.dto;

public record UserUpdateRequest(
        String firstName,
        String lastName,
        String phone,
        String sex,
        String email,
        Boolean enabled,
        String role
) {}
