package com.vet.auth.domain.ports.output;

public interface JwtPort {
    String generateAccessToken(Long userId, String username, String role);
    String generateRefreshToken(Long userId, String username);
    boolean validateToken(String token);
    String extractUsername(String token);
    Long extractUserId(String token);
}
