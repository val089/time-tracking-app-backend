package com.timetracking.security.jwt;

import java.io.IOException;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;

import com.timetracking.security.service.UserDetailsServiceImpl;

/**
 * Filtr sprawdzający tokeny JWT w żądaniach przychodzących.
 * Uruchamiany dla każdego żądania HTTP przychodzącego do aplikacji.
 */
public class JwtAuthenticationFilter extends OncePerRequestFilter {
    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private UserDetailsServiceImpl userDetailsService;

    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        try {
            // 1. Pobierz token JWT z nagłówka Authorization
            String jwt = parseJwt(request);
            
            // 2. Jeśli token istnieje i jest prawidłowy
            if (jwt != null && jwtUtils.validateJwtToken(jwt)) {
                // 3. Pobierz nazwę użytkownika z tokenu
                String username = jwtUtils.getUserNameFromJwtToken(jwt);

                // 4. Załaduj dane użytkownika
                UserDetails userDetails = userDetailsService.loadUserByUsername(username);
                
                // 5. Utwórz obiekt uwierzytelnienia
                UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities());
                
                // 6. Ustaw dodatkowe informacje o żądaniu
                authentication.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));

                // 7. Ustaw uwierzytelnienie w kontekście bezpieczeństwa
                SecurityContextHolder.getContext().setAuthentication(authentication);
            }
        } catch (Exception e) {
            logger.error("Nie można ustawić uwierzytelnienia użytkownika: {}", e.getMessage());
        }

        // Kontynuuj łańcuch filtrów
        filterChain.doFilter(request, response);
    }

    /**
     * Pobiera token JWT z nagłówka Authorization.
     * Format nagłówka: "Bearer token"
     */
    private String parseJwt(HttpServletRequest request) {
        String headerAuth = request.getHeader("Authorization");

        if (StringUtils.hasText(headerAuth) && headerAuth.startsWith("Bearer ")) {
            // Usuń prefix "Bearer " i zwróć sam token
            return headerAuth.substring(7);
        }

        return null;
    }
}
