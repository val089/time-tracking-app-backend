package com.timetracking.repository;

import com.timetracking.entity.Role;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository

// interfejs repozytorium dla encji Role
// Integer - typ klucza głównego
// Spring automatycznie implementuje podstawowe operacje!

// Gotowe metody "za darmo":
// save(), findById(), findAll(), delete(), count() itd.

// Query Methods - Spring "zgaduje" SQL z nazwy metody:
// findByName(String name) → SELECT * FROM roles WHERE name = ?
// existsByName(String name) → SELECT COUNT(*) > 0 FROM roles WHERE name = ?

// Zaawansowane Query Methods:
// findByUserId(Integer userId) - znajdź po ID użytkownika
// findByUserAndWorkDateBetween(...) - znajdź w zakresie dat dla konkretnego użytkownika
// findByWorkDateBetween(...) - wszystkie wpisy w zakresie dat
public interface RoleRepository extends JpaRepository<Role, Integer> {

    Optional<Role> findByName(String name);

    boolean existsByName(String name);
}
