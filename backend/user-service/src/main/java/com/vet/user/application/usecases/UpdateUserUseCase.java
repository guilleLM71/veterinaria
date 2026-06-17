package com.vet.user.application.usecases;

import com.vet.user.domain.model.User;
import com.vet.user.domain.ports.output.UserRepositoryPort;
import java.time.LocalDateTime;

public class UpdateUserUseCase {
    private final UserRepositoryPort userRepository;
    public UpdateUserUseCase(UserRepositoryPort userRepository) { this.userRepository = userRepository; }
    public User execute(Long id, User updatedUser) {
        User existing = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));
        if (updatedUser.getFirstName() != null) existing.setFirstName(updatedUser.getFirstName());
        if (updatedUser.getLastName() != null) existing.setLastName(updatedUser.getLastName());
        if (updatedUser.getPhone() != null) existing.setPhone(updatedUser.getPhone());
        if (updatedUser.getSex() != null) existing.setSex(updatedUser.getSex());
        if (updatedUser.getEmail() != null) existing.setEmail(updatedUser.getEmail());
        if (updatedUser.getRole() != null) existing.setRole(updatedUser.getRole());
        if (updatedUser.isEnabled() != existing.isEnabled()) existing.setEnabled(updatedUser.isEnabled());
        existing.setUpdatedAt(LocalDateTime.now());
        return userRepository.save(existing);
    }
}
