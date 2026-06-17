package com.vet.user.infrastructure.config;

import com.vet.user.application.usecases.*;
import com.vet.user.domain.ports.output.UserRepositoryPort;
import com.vet.user.infrastructure.adapters.output.persistence.JpaUserRepository;
import com.vet.user.infrastructure.adapters.output.persistence.UserRepositoryAdapter;
import com.vet.user.infrastructure.adapters.output.persistence.mapper.UserEntityMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

@Configuration
public class BeanConfig {

    @Bean
    public UserRepositoryPort userRepositoryPort(JpaUserRepository jpaUserRepository, UserEntityMapper mapper) {
        return new UserRepositoryAdapter(jpaUserRepository, mapper);
    }

    @Bean
    public GetAllUsersUseCase getAllUsersUseCase(UserRepositoryPort userRepositoryPort) {
        return new GetAllUsersUseCase(userRepositoryPort);
    }

    @Bean
    public GetUserByIdUseCase getUserByIdUseCase(UserRepositoryPort userRepositoryPort) {
        return new GetUserByIdUseCase(userRepositoryPort);
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public CreateUserUseCase createUserUseCase(UserRepositoryPort userRepositoryPort, PasswordEncoder passwordEncoder) {
        return new CreateUserUseCase(userRepositoryPort, passwordEncoder);
    }

    @Bean
    public UpdateUserUseCase updateUserUseCase(UserRepositoryPort userRepositoryPort) {
        return new UpdateUserUseCase(userRepositoryPort);
    }

    @Bean
    public DeleteUserUseCase deleteUserUseCase(UserRepositoryPort userRepositoryPort) {
        return new DeleteUserUseCase(userRepositoryPort);
    }
}
