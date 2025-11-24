package com.timetracking.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity // JPA wie, że to klasa reprezentująca tabelę w bazie
@Table(name = "projects") // nazwa tabeli w PostgreSQL
@Data // (Lombok) - automatycznie generuje gettery, settery, toString, equals, hashCode
@NoArgsConstructor // (Lombok) - generuje konstruktor bezargumentowy
@AllArgsConstructor // (Lombok) - generuje konstruktor z wszystkimi argumentami
@Builder // (Lombok) - umożliwia budowanie obiektów za pomocą wzorca Builder

public class Project {
    @Id // klucz główny
    @GeneratedValue(strategy = GenerationType.IDENTITY) // autoinkrementacja w PostgreSQL
    private Long id;

    @Column(name = "name", length = 100, nullable = false) // ograniczenia bazodanowe
    private String name;

    @Column(name = "description", length = 500)
    private String description;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "is_active", nullable = false)
    @Builder.Default
    private Boolean isActive = true;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public Project(String name, String description, LocalDate startDate) {
        this.name = name;
        this.description = description;
        this.startDate = startDate;
    }

    @PrePersist
    protected void onCreate() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}