package com.vet.auth.application.dto;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        String tokenType,
        Long userId,
        String username,
        String email,
        String role
) {
    public AuthResponse(String accessToken, String refreshToken, Long userId, String username, String email, String role) {
        this(accessToken, refreshToken, "Bearer", userId, username, email, role);
    }
}
