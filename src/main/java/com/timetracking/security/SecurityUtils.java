package com.timetracking.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import com.timetracking.entity.User;
import com.timetracking.repository.UserRepository;
import com.timetracking.security.service.UserDetailsImpl;

/**
 * Klasa pomocnicza do operacji związanych z bezpieczeństwem.
 * Zawiera metody ułatwiające dostęp do danych zalogowanego użytkownika.
 */
public class SecurityUtils {

    /**
     * Pobiera ID zalogowanego użytkownika.
     * 
     * @return ID aktualnie zalogowanego użytkownika lub null, jeśli użytkownik nie jest zalogowany
     */
    public static Integer getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated() || 
            !(authentication.getPrincipal() instanceof UserDetailsImpl)) {
            return null;
        }
        
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userDetails.getId();
    }
    
    /**
     * Sprawdza, czy zalogowany użytkownik ma rolę administratora.
     * 
     * @return true jeśli użytkownik ma rolę ROLE_ADMIN, false w przeciwnym przypadku
     */
    public static boolean isAdmin() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return false;
        }
        
        return authentication.getAuthorities().stream()
            .anyMatch(authority -> authority.getAuthority().equals("ROLE_ADMIN"));
    }
    
    /**
     * Pobiera encję User dla aktualnie zalogowanego użytkownika.
     * 
     * @param userRepository repozytorium użytkowników
     * @return encja User aktualnie zalogowanego użytkownika lub null, jeśli użytkownik nie jest zalogowany
     */
    public static User getCurrentUser(UserRepository userRepository) {
        Integer currentUserId = getCurrentUserId();
        if (currentUserId == null) {
            return null;
        }
        
        return userRepository.findById(currentUserId).orElse(null);
    }
}
