package com.timetracking.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkHoursRequest {
    
    @NotNull(message = "User ID is required")
    private Integer userId;
    
    @NotNull(message = "Work date is required")
    private LocalDate workDate;
    
    @NotNull(message = "Hours worked is required")
    @DecimalMin(value = "0.1", message = "Hours worked must be at least 0.1")
    @DecimalMax(value = "24.0", message = "Hours worked cannot exceed 24.0")
    private BigDecimal hoursWorked;
    
    @Size(max = 500, message = "Comment cannot exceed 500 characters")
    private String comment;
}
