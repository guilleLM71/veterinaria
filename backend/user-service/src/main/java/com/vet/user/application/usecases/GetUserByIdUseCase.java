package com.vet.user.application.usecases;

import com.vet.user.domain.model.User;
import com.vet.user.domain.ports.output.UserRepositoryPort;

public class GetUserByIdUseCase {
    private final UserRepositoryPort userRepository;
    public GetUserByIdUseCase(UserRepositoryPort userRepository) { this.userRepository = userRepository; }
    public User execute(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
    }
}
