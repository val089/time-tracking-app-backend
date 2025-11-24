package com.timetracking.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

// Request - odbieranie danych DO serwera (request)
// Request ma walidację (@NotBlank, @Size)
// Request nie ma id, createdAt, updatedAt (generowane przez serwer)

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProjectRequest {
    @NotBlank(message = "Project name is required")
    @Size(min = 3, max = 100, message = "Project name must be between 3 and 100 characters")
    private String name;

    @Size(max = 500, message = "Description can be up to 500 characters")
    private String description;

    @NotNull(message = "Start date is required")
    private LocalDate startDate;

    private LocalDate endDate; // Opcjonalne

    private Boolean isActive; // Opcjonalne - domyślnie true w encji
}

