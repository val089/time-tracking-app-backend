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
 * Klasa ta jest odpowiedzialna za ładowanie danych użytkownika z bazy danych
 * w celu uwierzytelnienia.
 */
@Service
public class UserDetailsServiceImpl implements UserDetailsService {
    @Autowired
    UserRepository userRepository;

    /**
     * Ładuje dane użytkownika na podstawie nazwy użytkownika.
     * Metoda ta jest wywoływana przez Spring Security podczas uwierzytelniania użytkownika.
     *
     * @param username nazwa użytkownika
     * @return obiekt UserDetails zawierający dane użytkownika potrzebne do uwierzytelnienia
     * @throws UsernameNotFoundException jeśli użytkownik o podanej nazwie nie został znaleziony
     */
    @Override
    @Transactional
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new UsernameNotFoundException("User Not Found with username: " + username));

        return UserDetailsImpl.build(user);
    }
}
