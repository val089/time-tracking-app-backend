package com.timetracking.security.service;

import com.timetracking.entity.User;
import com.timetracking.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementacja interfejsu UserDetailsService z Spring Security.
 * 
 * Ta klasa odpowiada za ładowanie danych użytkownika podczas procesu uwierzytelniania.
 * Spring Security używa jej do odnajdywania użytkowników w systemie.
 * 
 * Jest to jeden z najważniejszych komponentów w systemie uwierzytelniania,
 * ponieważ łączy nasze źródło danych użytkowników (bazę danych) z mechanizmem
 * uwierzytelniania Spring Security.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    
    // Wstrzykiwanie repozytorium użytkowników
    @Autowired
    UserRepository userRepository;

    /**
     * Ładuje dane użytkownika na podstawie nazwy użytkownika.
     * 
     * Ta metoda jest wywoływana przez Spring Security podczas próby uwierzytelnienia.
     * Jej zadaniem jest:
     * 1. Odnalezienie użytkownika w bazie danych
     * 2. Jeśli użytkownik istnieje, zwrócenie obiektu UserDetails
     * 3. Jeśli użytkownik nie istnieje, zgłoszenie wyjątku UsernameNotFoundException
     *
     * @param username nazwa użytkownika (login)
     * @return obiekt UserDetails zawierający dane użytkownika
     * @throws UsernameNotFoundException jeśli użytkownik nie został znaleziony
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        // Szukamy użytkownika w bazie danych
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("Nie znaleziono użytkownika o nazwie: " + username));

        // Konwertujemy naszą encję User na obiekt UserDetails
        return UserDetailsImpl.build(user);
    }
}
