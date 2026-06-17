package com.vet.auth.domain.ports.output;

import com.vet.auth.domain.model.UserDomain;
import java.util.Optional;

public interface AuthRepositoryPort {
    Optional<UserDomain> findByUsername(String username);
    Optional<UserDomain> findByEmail(String email);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    UserDomain save(UserDomain userDomain);
}
