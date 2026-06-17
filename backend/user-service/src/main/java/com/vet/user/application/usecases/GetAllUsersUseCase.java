package com.vet.user.application.usecases;

import com.vet.user.domain.model.User;
import com.vet.user.domain.ports.output.UserRepositoryPort;
import java.util.List;

public class GetAllUsersUseCase {
    private final UserRepositoryPort userRepository;
    public GetAllUsersUseCase(UserRepositoryPort userRepository) { this.userRepository = userRepository; }
    public List<User> execute() { return userRepository.findAll(); }
}
