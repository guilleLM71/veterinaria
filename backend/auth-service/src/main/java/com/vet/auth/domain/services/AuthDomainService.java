package com.vet.auth.domain.services;

import com.vet.auth.domain.model.Role;
import com.vet.auth.domain.model.UserDomain;
import com.vet.auth.domain.ports.output.AuthRepositoryPort;
import com.vet.auth.domain.ports.output.JwtPort;
import com.vet.auth.domain.ports.output.PasswordEncoderPort;

public class AuthDomainService {

    private final AuthRepositoryPort authRepository;
    private final PasswordEncoderPort passwordEncoder;
    private final JwtPort jwtPort;

    public AuthDomainService(AuthRepositoryPort authRepository, PasswordEncoderPort passwordEncoder, JwtPort jwtPort) {
        this.authRepository = authRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtPort = jwtPort;
    }

    public UserDomain register(String username, String email, String password, String firstName, String lastName, String phone, Role role) {
        if (authRepository.existsByUsername(username)) {
            throw new IllegalArgumentException("Username already exists");
        }
        if (authRepository.existsByEmail(email)) {
            throw new IllegalArgumentException("Email already exists");
        }

        UserDomain user = new UserDomain();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(passwordEncoder.encode(password));
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setEnabled(true);
        user.setRole(role);
        user.setCreatedAt(java.time.LocalDateTime.now());

        return authRepository.save(user);
    }

    public String login(String username, String rawPassword) {
        UserDomain user = authRepository.findByUsername(username)
                .orElseThrow(() -> new IllegalArgumentException("Invalid credentials"));

        if (!user.isEnabled()) {
            throw new IllegalStateException("User is disabled");
        }

        if (!passwordEncoder.matches(rawPassword, user.getPassword())) {
            throw new IllegalArgumentException("Invalid credentials");
        }

        return jwtPort.generateAccessToken(user.getId(), user.getUsername(), user.getRole().name());
    }

    public String refreshToken(Long userId, String username) {
        return jwtPort.generateAccessToken(userId, username, "");
    }

    public boolean validateToken(String token) {
        return jwtPort.validateToken(token);
    }
}
