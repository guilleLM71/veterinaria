package com.vet.user.infrastructure.adapters.output.persistence;

import com.vet.user.infrastructure.adapters.output.persistence.entity.UserEntity;
import org.springframework.boot.CommandLineRunner;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

@Component
@Order(1)
public class UserDataInitializer implements CommandLineRunner {

    private static final String DEFAULT_PASSWORD =
            "$2b$10$Xz2/Sfo1TWygd7Zo.h7cE.0PX5VPJPHSKH1/DjHyfyhZ9y5rmpW/2";

    private final JpaUserRepository userRepository;

    public UserDataInitializer(JpaUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public void run(String... args) {
        seedUser("drperez", "perez@vetsystem.com", "Carlos", "Pérez", "555-0002", 2L, true);
        seedUser("dralopez", "lopez@vetsystem.com", "Ana", "López", "555-0003", 2L, true);
        seedUser("recepcionista", "recep@vetsystem.com", "María", "González", "555-0004", 3L, true);
        seedUser("inventario", "inv@vetsystem.com", "Roberto", "García", "555-0005", 4L, false);
        seedUser("maria.gonzalez", "maria@cliente.com", "María", "González", "555-1001", 5L, true);
        seedUser("juan.perez", "juan@cliente.com", "Juan", "Pérez", "555-1002", 5L, true);
        seedUser("ana.lopez", "ana@cliente.com", "Ana", "López", "555-1003", 5L, true);
        seedUser("carlos.rodriguez", "carlos@cliente.com", "Carlos", "Rodríguez", "555-1004", 5L, true);
    }

    private void seedUser(String username, String email, String firstName, String lastName,
                          String phone, Long roleId, boolean enabled) {
        if (userRepository.existsByUsername(username)) return;

        UserEntity user = new UserEntity();
        user.setUsername(username);
        user.setEmail(email);
        user.setPassword(DEFAULT_PASSWORD);
        user.setFirstName(firstName);
        user.setLastName(lastName);
        user.setPhone(phone);
        user.setRoleId(roleId);
        user.setEnabled(enabled);
        userRepository.save(user);
    }
}
