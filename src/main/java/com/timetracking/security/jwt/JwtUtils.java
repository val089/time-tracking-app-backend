package com.timetracking.security.jwt;

import java.security.Key;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.stereotype.Component;

import com.timetracking.security.service.UserDetailsImpl;

import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.MalformedJwtException;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.UnsupportedJwtException;
import io.jsonwebtoken.security.Keys;

/**
 * Klasa narzędziowa do pracy z tokenami JWT.
 * JWT (JSON Web Token) to standard używany do bezpiecznej wymiany informacji.
 */
@Component
public class JwtUtils {
    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    // Sekretny klucz użyty do podpisywania tokenów JWT, pobrany z konfiguracji
    @Value("${app.jwt.secret}")
    private String jwtSecret;

    // Czas ważności tokenu JWT w milisekundach, pobrany z konfiguracji
    @Value("${app.jwt.expirationMs}")
    private int jwtExpirationMs;

    /**
     * Generuje token JWT po udanym logowaniu użytkownika.
     * 
     * @param authentication obiekt zawierający dane zalogowanego użytkownika
     * @return wygenerowany token JWT w formie stringa
     */
    public String generateJwtToken(Authentication authentication) {
        UserDetailsImpl userPrincipal = (UserDetailsImpl) authentication.getPrincipal();

        // Dodanie informacji o rolach użytkownika do tokenu
        Map<String, Object> claims = new HashMap<>();
        claims.put("roles", userPrincipal.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.toList()));

        // Budowanie tokenu JWT
        return Jwts.builder()
                .setClaims(claims)                             // Dodanie ról
                .setSubject(userPrincipal.getUsername())       // Nazwa użytkownika
                .setIssuedAt(new Date())                       // Czas wystawienia
                .setExpiration(new Date(System.currentTimeMillis() + jwtExpirationMs)) // Czas wygaśnięcia
                .signWith(getSigningKey(), SignatureAlgorithm.HS512)  // Podpisanie tokenu
                .compact();                                   // Konwersja na string
    }

    /**
     * Tworzy klucz do podpisywania tokenów JWT.
     */
    private Key getSigningKey() {
        return Keys.hmacShaKeyFor(jwtSecret.getBytes());
    }

    /**
     * Pobiera nazwę użytkownika z tokenu JWT.
     * 
     * @param token token JWT
     * @return nazwa użytkownika zapisana w tokenie
     */
    public String getUserNameFromJwtToken(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token)
                .getBody()
                .getSubject();
    }

    /**
     * Sprawdza, czy token JWT jest prawidłowy.
     * 
     * @param token token JWT do weryfikacji
     * @return true jeśli token jest prawidłowy, false w przeciwnym przypadku
     */
    public boolean validateJwtToken(String token) {
        try {
            // Próba sparsowania tokenu - jeśli się powiedzie, token jest prawidłowy
            Jwts.parserBuilder()
                .setSigningKey(getSigningKey())
                .build()
                .parseClaimsJws(token);
            return true;
        } catch (MalformedJwtException e) {
            logger.error("Nieprawidłowy token JWT: {}", e.getMessage());
        } catch (ExpiredJwtException e) {
            logger.error("Token JWT wygasł: {}", e.getMessage());
        } catch (UnsupportedJwtException e) {
            logger.error("Token JWT nie jest obsługiwany: {}", e.getMessage());
        } catch (IllegalArgumentException e) {
            logger.error("Ciąg claims JWT jest pusty: {}", e.getMessage());
        }
        return false;
    }
}
