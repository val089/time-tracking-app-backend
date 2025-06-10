package com.timetracking.security;

/**
 * Enum definiujący dostępne role w systemie.
 * 
 * Nazwy ról są zgodne z konwencją Spring Security (prefiks "ROLE_").
 * Spring Security rozpoznaje uprawnienia zaczynające się od "ROLE_" jako role,
 * które mogą być używane w adnotacjach @PreAuthorize i w konfiguracji dostępu.
 * 
 * Role w aplikacji:
 * - ROLE_USER: standardowy użytkownik, może zarządzać tylko swoimi godzinami pracy
 * - ROLE_ADMIN: administrator, zarządza użytkownikami, rolami i ma dostęp do wszystkich godzin pracy
 */
public enum ERole {
    ROLE_USER,    // Rola dla standardowego użytkownika
    ROLE_ADMIN    // Rola dla administratora
}
