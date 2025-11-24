package com.timetracking.dto;

import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Dlaczego używamy DTO zamiast bezpośrednio Entity?
// Powody:
// Bezpieczeństwo - nie eksponujemy hasła użytkownika
// Kontrola - możemy wybierać które pola wysłać
// Stabilność API - zmiany w bazie nie psują API
// Serializacja - łatwiejsze konwertowanie do JSON

@Data // gettery, settery, toString, equals, hashCode
@NoArgsConstructor // dla Jackson JSON deserializacji
@AllArgsConstructor // lombok generuje konstruktor z wszystkimi polami
@Builder // dla Builder Pattern
public class UserDTO implements Serializable {

    private Integer id;
    private String username;
    private String email;
    private String firstName;
    private String lastName;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    @Builder.Default
    private Set<RoleDTO> roles = new HashSet<>();

    public void addRole(RoleDTO role) {
        this.roles.add(role);
    }
}


// TAK! Konstruktor w UserDTO jest zbędny!
// Co się dzieje:
// Lombok generuje: UserDTO(Integer id, String username, String email, String firstName, String lastName, LocalDateTime createdAt, LocalDateTime updatedAt, Set<RoleDTO> roles)
// Ty dodajesz: UserDTO(Integer id, String username, String email)
// Wynik: Niepotrzebna redundancja

// Dlaczego usunąłem konstruktor:
// 1. Lombok daje lepsze rozwiązania:
// Zamiast: new UserDTO(1, "admin", "admin@example.com")
// Masz Builder Pattern:
// UserDTO user = UserDTO.builder()
//     .id(1)
//     .username("admin")
//     .email("admin@example.com")
//     .firstName("Admin")
//     .lastName("User")
//     .build();

// 2. Lub AllArgsConstructor:
// Jeśli potrzebujesz wszystkie pola:
// UserDTO user = new UserDTO(1, "admin", "admin@example.com", 
//                           "Admin", "User", LocalDateTime.now(), 
//                           LocalDateTime.now(), new HashSet<>());

// 3. Lub NoArgsConstructor + settery:
// UserDTO user = new UserDTO();
// user.setId(1);
// user.setUsername("admin");
// user.setEmail("admin@example.com");

//  Zasada dla DTO:
// ✅ DOBRZE - tylko Lombok:
// @Data
// @NoArgsConstructor
// @AllArgsConstructor  
// @Builder
// public class UserDTO {
//     // tylko pola i metody biznesowe
    
//     public void addRole(RoleDTO role) {  // OK - logika biznesowa
//         this.roles.add(role);
//     }
// }

// ❌ ŹLE - mieszanie z Lombok:
// @AllArgsConstructor  // Lombok generuje konstruktor
// public class UserDTO {
    
//     public UserDTO(String username) {  // KONFLIKT! Niepotrzebne
//         this.username = username;
//     }
// }

//  Kiedy dodawać własne konstruktory:
// ✅ WARTO gdy:
// Potrzebujesz specjalnej logiki podczas tworzenia
// Masz walidację w konstruktorze
// Robisz konwersję danych
// ❌ NIE WARTO gdy:
// Lombok już to robi (@AllArgsConstructor, @Builder)
// To tylko proste przypisanie pól
// Duplikujesz funkcjonalność Lombok
// 🎯 Odpowiedź na Twoje pytanie:
// TAK - konstruktor w UserDTO był zbędny!

// Zasada: Jeśli używasz Lombok, pozwól mu robić swoją robotę. Dodawaj tylko konstruktory z unikalną logiką biznesową.

// Teraz UserDTO jest czystszy i bardziej profesjonalny! ✨

// Masz więcej takich wątpliwości w innych DTO? Mogę przejrzeć całą aplikację! 🔍