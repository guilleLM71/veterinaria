package com.vet.auth.infrastructure.config;

import com.vet.auth.application.usecases.LoginUseCase;
import com.vet.auth.application.usecases.RegisterUseCase;
import com.vet.auth.domain.ports.output.AuthRepositoryPort;
import com.vet.auth.domain.ports.output.JwtPort;
import com.vet.auth.domain.ports.output.PasswordEncoderPort;
import com.vet.auth.infrastructure.adapters.output.persistence.AuthRepositoryAdapter;
import com.vet.auth.infrastructure.adapters.output.persistence.JpaAuthRepository;
import com.vet.auth.infrastructure.adapters.output.persistence.JpaRoleRepository;
import com.vet.auth.infrastructure.adapters.output.persistence.mapper.UserEntityMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class BeanConfig {

    @Bean
    public AuthRepositoryPort authRepositoryPort(JpaAuthRepository jpaAuthRepository, JpaRoleRepository jpaRoleRepository, UserEntityMapper mapper) {
        return new AuthRepositoryAdapter(jpaAuthRepository, jpaRoleRepository, mapper);
    }

    @Bean
    public LoginUseCase loginUseCase(AuthRepositoryPort authRepositoryPort, PasswordEncoderPort passwordEncoderPort, JwtPort jwtPort) {
        return new LoginUseCase(authRepositoryPort, passwordEncoderPort, jwtPort);
    }

    @Bean
    public RegisterUseCase registerUseCase(AuthRepositoryPort authRepositoryPort, PasswordEncoderPort passwordEncoderPort, JwtPort jwtPort) {
        return new RegisterUseCase(authRepositoryPort, passwordEncoderPort, jwtPort);
    }
}
