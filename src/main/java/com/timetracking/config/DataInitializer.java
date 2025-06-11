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
            
            // Przypisanie roli ADMIN i USER
            Set<Role> roles = new HashSet<>();
            Role adminRole = roleRepository.findByName(ERole.ROLE_ADMIN.name())
                    .orElseThrow(() -> new RuntimeException("Error: Role ADMIN is not found."));
            Role userRole = roleRepository.findByName(ERole.ROLE_USER.name())
                    .orElseThrow(() -> new RuntimeException("Error: Role USER is not found."));
            roles.add(adminRole);
            roles.add(userRole);
            adminUser.setRoles(roles);
            
            // Zapisanie użytkownika
            userRepository.save(adminUser);
            
            System.out.println("Admin user created successfully!");
        } else {
            System.out.println("Admin user already exists.");
        }

        // Tworzenie przykładowych użytkowników z UsersExample.md
        createExampleUsersIfNotExist();
    }

    /**
     * Tworzy przykładowych użytkowników z pliku UsersExample.md, jeśli nie istnieją.
     */
    private void createExampleUsersIfNotExist() {
        Role userRole = roleRepository.findByName(ERole.ROLE_USER.name())
                .orElseThrow(() -> new RuntimeException("Error: Role USER is not found."));

        // Lista przykładowych użytkowników do utworzenia
        String[][] exampleUsers = {
                {"user1", "password123", "user1@example.com", "Jan", "Kowalski"},
                {"user2", "password123", "user2@example.com", "Anna", "Nowak"},
                {"manager1", "manager123", "manager1@example.com", "Piotr", "Manager"},
                {"dev1", "developer123", "dev1@example.com", "Michał", "Developer"},
                {"tester1", "tester123", "tester1@example.com", "Katarzyna", "Tester"},
                {"projectmanager", "project123", "pm@example.com", "Adam", "ProjectManager"}
        };

        for (String[] userData : exampleUsers) {
            String username = userData[0];
            String password = userData[1];
            String email = userData[2];
            String firstName = userData[3];
            String lastName = userData[4];

            // Sprawdź czy użytkownik już istnieje
            if (userRepository.findByUsername(username).isEmpty()) {
                User user = new User(
                        username,
                        email,
                        passwordEncoder.encode(password)
                );
                user.setFirstName(firstName);
                user.setLastName(lastName);

                // Przypisanie roli USER
                Set<Role> roles = new HashSet<>();
                roles.add(userRole);
                user.setRoles(roles);

                // Zapisanie użytkownika
                userRepository.save(user);

                System.out.println("Example user '" + username + "' created successfully!");
            } else {
                System.out.println("Example user '" + username + "' already exists.");
            }
        }
    }
}
