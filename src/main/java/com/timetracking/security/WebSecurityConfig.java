package com.timetracking.security;

import com.timetracking.security.jwt.JwtAuthenticationEntryPoint;
import com.timetracking.security.jwt.JwtAuthenticationFilter;
import com.timetracking.security.service.UserDetailsServiceImpl;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.dao.DaoAuthenticationProvider;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * Konfiguracja zabezpieczeń aplikacji.
 * Ta klasa określa, jak Spring Security ma zabezpieczać aplikację.
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class WebSecurityConfig {
    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    @Autowired
    private JwtAuthenticationEntryPoint unauthorizedHandler;

    /**
     * Tworzy filtr JWT, który będzie sprawdzał tokeny w żądaniach.
     */
    @Bean
    public JwtAuthenticationFilter authenticationJwtTokenFilter() {
        return new JwtAuthenticationFilter();
    }

    /**
     * Konfiguruje provider uwierzytelniania, który używa userDetailsService i encodera haseł.
     */
    @Bean
    public DaoAuthenticationProvider authenticationProvider() {
        DaoAuthenticationProvider authProvider = new DaoAuthenticationProvider();
        authProvider.setUserDetailsService(userDetailsService);
        authProvider.setPasswordEncoder(passwordEncoder());
        return authProvider;
    }

    /**
     * Tworzy menedżera uwierzytelniania używanego podczas logowania.
     */
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    /**
     * Definiuje encoder haseł - używamy BCrypt do bezpiecznego przechowywania haseł.
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Konfiguruje główne zabezpieczenia HTTP aplikacji.
     * Ta metoda określa, które endpointy są publiczne, a które wymagają uwierzytelnienia.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // Wyłączamy CSRF, ponieważ używamy bezstanowego JWT
            .csrf(csrf -> csrf.disable())
            
            // Obsługa nieautoryzowanego dostępu
            .exceptionHandling(exception -> exception.authenticationEntryPoint(unauthorizedHandler))
            
            // Używamy bezstanowej sesji, bo JWT jest bezstanowy
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            
            // Konfiguracja dostępu do endpointów
            .authorizeHttpRequests(auth -> auth
                // Publiczne endpointy (bez uwierzytelniania)
                .requestMatchers("/api/auth/**").permitAll()  // Logowanie i rejestracja
                .requestMatchers("/api/health/**").permitAll() // Sprawdzanie zdrowia aplikacji
                
                // Endpointy tylko dla administratorów
                .requestMatchers("/api/users/**").hasAnyAuthority("ROLE_ADMIN")
                .requestMatchers("/api/roles/**").hasAnyAuthority("ROLE_ADMIN")
                
                // Endpointy dla użytkowników i administratorów
                .requestMatchers("/api/work-hours/**").hasAnyAuthority("ROLE_USER", "ROLE_ADMIN")
                
                // Wszystkie inne endpointy wymagają uwierzytelnienia
                .anyRequest().authenticated()
            );
        
        // Dodanie providera uwierzytelniania
        http.authenticationProvider(authenticationProvider());
        
        // Dodanie naszego filtra JWT przed standardowym filtrem Spring Security
        http.addFilterBefore(authenticationJwtTokenFilter(), UsernamePasswordAuthenticationFilter.class);
        
        return http.build();
    }
}
