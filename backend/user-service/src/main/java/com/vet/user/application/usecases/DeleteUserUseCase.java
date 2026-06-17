package com.vet.user.application.usecases;

import com.vet.user.domain.ports.output.UserRepositoryPort;

public class DeleteUserUseCase {
    private final UserRepositoryPort userRepository;
    public DeleteUserUseCase(UserRepositoryPort userRepository) { this.userRepository = userRepository; }
    public void execute(Long id) {
        if (!userRepository.findById(id).isPresent()) {
            throw new RuntimeException("User not found with id: " + id);
        }
        userRepository.deleteById(id);
    }
}
