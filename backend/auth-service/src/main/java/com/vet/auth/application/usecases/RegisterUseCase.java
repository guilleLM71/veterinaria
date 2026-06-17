package com.vet.auth.application.usecases;

import com.vet.auth.application.dto.AuthResponse;
import com.vet.auth.application.dto.RegisterRequest;
import com.vet.auth.domain.model.Role;
import com.vet.auth.domain.model.UserDomain;
import com.vet.auth.domain.ports.output.AuthRepositoryPort;
import com.vet.auth.domain.ports.output.JwtPort;
import com.vet.auth.domain.ports.output.PasswordEncoderPort;

public class RegisterUseCase {

    private final AuthRepositoryPort authRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final JwtPort jwtPort;

    public RegisterUseCase(AuthRepositoryPort authRepository, PasswordEncoderPort passwordEncoder, JwtPort jwtPort) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtPort = jwtPort;
    }

    public AuthResponse execute(RegisterRequest request) {
        if (authRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (authRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        Role role;
        try {
            role = Role.valueOf(request.role().toUpperCase());
        } catch (IllegalArgumentException e) {
            role = Role.CLIENTE;
        }

        UserDomain user = new UserDomain();
        user.setUsername(request.username());
        user.setEmail(request.email());
        user.setPassword(passwordEncoder.encode(request.password()));
        user.setFirstName(request.firstName());
        user.setLastName(request.lastName());
        user.setPhone(request.phone());
        user.setEnabled(true);
        user.setRole(role);
        user.setCreatedAt(java.time.LocalDateTime.now());

        UserDomain savedUser = authRepository.save(user);

        String accessToken = jwtPort.generateAccessToken(savedUser.getId(), savedUser.getUsername(), savedUser.getRole().name());
        String refreshToken = jwtPort.generateRefreshToken(savedUser.getId(), savedUser.getUsername());

        return new AuthResponse(accessToken, refreshToken, savedUser.getId(), savedUser.getUsername(), savedUser.getEmail(), savedUser.getRole().name());
    }
}
