package com.timetracking.dto;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WorkHoursDTO implements Serializable {
    
    private Integer id;
    private Integer userId;
    private String username;
    private LocalDate workDate;
    private BigDecimal hoursWorked;
    private String comment;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public WorkHoursDTO(Integer userId, LocalDate workDate, BigDecimal hoursWorked) {
        this.userId = userId;
        this.workDate = workDate;
        this.hoursWorked = hoursWorked;
    }
}
