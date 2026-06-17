package com.vet.auth.infrastructure.adapters.output.persistence;

import com.vet.auth.domain.model.UserDomain;
import com.vet.auth.domain.model.Role;
import com.vet.auth.domain.ports.output.AuthRepositoryPort;
import com.vet.auth.infrastructure.adapters.output.persistence.entity.UserEntity;
import com.vet.auth.infrastructure.adapters.output.persistence.entity.RoleEntity;
import com.vet.auth.infrastructure.adapters.output.persistence.mapper.UserEntityMapper;
import java.util.Optional;

public class AuthRepositoryAdapter implements AuthRepositoryPort {

    private final JpaAuthRepository jpaAuthRepository;
    private final JpaRoleRepository jpaRoleRepository;
    private final UserEntityMapper mapper;

    public AuthRepositoryAdapter(JpaAuthRepository jpaAuthRepository, JpaRoleRepository jpaRoleRepository, UserEntityMapper mapper) {
        this.jpaAuthRepository = jpaAuthRepository;
        this.jpaRoleRepository = jpaRoleRepository;
        this.mapper = mapper;
    }

    @Override
    public Optional<UserDomain> findByUsername(String username) {
        return jpaAuthRepository.findByUsername(username)
                .map(mapper::toDomain);
    }

    @Override
    public Optional<UserDomain> findByEmail(String email) {
        return jpaAuthRepository.findByEmail(email)
                .map(mapper::toDomain);
    }

    @Override
    public boolean existsByUsername(String username) {
        return jpaAuthRepository.existsByUsername(username);
    }

    @Override
    public boolean existsByEmail(String email) {
        return jpaAuthRepository.existsByEmail(email);
    }

    @Override
    public UserDomain save(UserDomain userDomain) {
        UserEntity entity = mapper.toEntity(userDomain);
        if (userDomain.getRole() != null) {
            RoleEntity roleEntity = jpaRoleRepository.findByName(userDomain.getRole().name())
                    .orElseThrow(() -> new RuntimeException("Role not found: " + userDomain.getRole().name()));
            entity.setRole(roleEntity);
        }
        UserEntity saved = jpaAuthRepository.save(entity);
        return mapper.toDomain(saved);
    }
}
