package com.timetracking.config;

import com.timetracking.entity.Role;
import com.timetracking.entity.User;
import com.timetracking.repository.RoleRepository;
import com.timetracking.repository.UserRepository;
import com.timetracking.security.ERole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.HashSet;
import java.util.Set;

/**
 * Klasa inicjalizująca podstawowe dane w aplikacji przy starcie.
 * Używana do tworzenia użytkownika admin, jeśli nie istnieje.
 * Klasa Implementuje interfejs CommandLineRunner.
 * Ta klasa uruchamia się przy starcie aplikacji i
 * - Sprawdza, czy istnieją role ROLE_ADMIN i ROLE_USER, a jeśli nie, tworzy je
 * - Sprawdza, czy istnieje użytkownik admin, a jeśli nie, tworzy go z hasłem "admin" i przypisuje mu rolę ROLE_ADMIN
 */
@Component
public class DataInitializer implements CommandLineRunner {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) throws Exception {
        // Sprawdzanie i tworzenie ról, jeśli nie istnieją
        if (roleRepository.findByName(ERole.ROLE_ADMIN.name()).isEmpty()) {
            Role adminRole = new Role();
            adminRole.setName(ERole.ROLE_ADMIN.name());
            roleRepository.save(adminRole);
        }

        if (roleRepository.findByName(ERole.ROLE_USER.name()).isEmpty()) {
            Role userRole = new Role();
            userRole.setName(ERole.ROLE_USER.name());
            roleRepository.save(userRole);
        }

        // Sprawdź czy admin istnieje, jeśli nie - utwórz go
        if (userRepository.findByUsername("admin").isEmpty()) {
            // Tworzenie użytkownika admin
            User adminUser = new User(
                    "admin",
                    "admin@example.com",
                    passwordEncoder.encode("admin")
            );
            adminUser.setFirstName("Admin");
            adminUser.setLastName("User");
            
            // Przypisanie roli ADMIN
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN.name())
                    .orElseThrow(() -> new RuntimeException("Error: Role ADMIN is not found."));
            roles.add(adminRole);
            adminUser.setRoles(roles);
            
            // Zapisanie użytkownika
            userRepository.save(adminUser);
            
            System.out.println("Admin user created successfully!");
        } else {
            System.out.println("Admin user already exists.");
        }
    }
}
