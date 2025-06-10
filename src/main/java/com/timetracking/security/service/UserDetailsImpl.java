package com.timetracking.security.service;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.timetracking.entity.User;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

/**
 * Implementacja interfejsu UserDetails z Spring Security.
 * 
 * UserDetails to interfejs wykorzystywany przez Spring Security do przechowywania
 * danych zalogowanego użytkownika potrzebnych do uwierzytelnienia i autoryzacji.
 * Ta klasa jest mostem między naszym modelem User a wymaganiami Spring Security.
 */
public class UserDetailsImpl implements UserDetails {
    private static final long serialVersionUID = 1L;

    // Podstawowe dane użytkownika
    private Integer id;
    private String username;
    private String email;
    
    // Hasło jest oznaczone jako @JsonIgnore, aby nie było widoczne w odpowiedziach JSON
    @JsonIgnore
    private String password;
    
    // Uprawnienia użytkownika (role)
    private Collection<? extends GrantedAuthority> authorities;

    /**
     * Konstruktor klasy UserDetailsImpl.
     */
    public UserDetailsImpl(Integer id, String username, String email, String password,
            Collection<? extends GrantedAuthority> authorities) {
        this.id = id;
        this.username = username;
        this.email = email;
        this.password = password;
        this.authorities = authorities;
    }

    /**
     * Metoda fabryczna tworząca obiekt UserDetailsImpl na podstawie naszego modelu User.
     * 
     * @param user encja użytkownika z bazy danych
     * @return obiekt UserDetailsImpl gotowy do użycia przez Spring Security
     */
    public static UserDetailsImpl build(User user) {
        // Konwersja ról użytkownika na obiekty GrantedAuthority wymagane przez Spring Security
        List<GrantedAuthority> authorities = user.getRoles().stream()
                .map(role -> new SimpleGrantedAuthority(role.getName()))
                .collect(Collectors.toList());

        return new UserDetailsImpl(
                user.getId(),
                user.getUsername(),
                user.getEmail(),
                user.getPassword(),
                authorities);
    }

    // Gettery dla danych specyficznych dla naszej aplikacji

    /**
     * Pobiera ID użytkownika.
     */
    public Integer getId() {
        return id;
    }

    /**
     * Pobiera email użytkownika.
     */
    public String getEmail() {
        return email;
    }

    // Implementacja metod z interfejsu UserDetails

    /**
     * Pobiera uprawnienia (role) użytkownika.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return authorities;
    }

    /**
     * Pobiera zahashowane hasło użytkownika.
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Pobiera nazwę użytkownika.
     */
    @Override
    public String getUsername() {
        return username;
    }

    // Poniższe metody zwracają true, co oznacza, że konto nigdy nie wygasa,
    // nie jest blokowane, a dane uwierzytelniające są zawsze ważne.
    // W rzeczywistej aplikacji mogłyby zależeć od stanu użytkownika w bazie danych.

    @Override
    public boolean isAccountNonExpired() {
        return true; // Konto nigdy nie wygasa
    }

    @Override
    public boolean isAccountNonLocked() {
        return true; // Konto nigdy nie jest blokowane
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true; // Dane uwierzytelniające nigdy nie wygasają
    }

    @Override
    public boolean isEnabled() {
        return true; // Konto jest zawsze aktywne
    }

    // Metody equals i hashCode są ważne dla porównywania obiektów UserDetailsImpl
    // Używamy tylko id do porównywania, bo to wystarczy do identyfikacji użytkownika

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        UserDetailsImpl user = (UserDetailsImpl) o;
        return Objects.equals(id, user.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
}
