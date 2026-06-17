package com.vet.auth.application.usecases;

import com.vet.auth.application.dto.AuthResponse;
import com.vet.auth.application.dto.LoginRequest;
import com.vet.auth.domain.model.Role;
import com.vet.auth.domain.model.UserDomain;
import com.vet.auth.domain.ports.output.AuthRepositoryPort;
import com.vet.auth.domain.ports.output.JwtPort;
import com.vet.auth.domain.ports.output.PasswordEncoderPort;

public class LoginUseCase {

    private final AuthRepositoryPort authRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final JwtPort jwtPort;

    public LoginUseCase(AuthRepositoryPort authRepository, PasswordEncoderPort passwordEncoder, JwtPort jwtPort) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtPort = jwtPort;
    }

    public AuthResponse execute(LoginRequest request) {
        UserDomain user = authRepository.findByUsername(request.username())
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!user.isEnabled()) {
            throw new IllegalStateException("User is disabled");
        }

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        String accessToken = jwtPort.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());
        String refreshToken = jwtPort.generateRefreshToken(user.getId(), user.getUsername());

        return new AuthResponse(accessToken, refreshToken, user.getId(), user.getUsername(), user.getEmail(), user.getRole().name());
    }
}
