package com.timetracking.entity;

import jakarta.persistence.*;
import lombok.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "work_hours")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(of = {"id", "user", "workDate"})
@ToString(exclude = {"user"})
public class WorkHours {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "work_date", nullable = false)
    private LocalDate workDate;

    @Column(name = "hours_worked", nullable = false, precision = 4, scale = 2)
    private BigDecimal hoursWorked;

    @Column(name = "comment")
    private String comment;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    public WorkHours(User user, LocalDate workDate, BigDecimal hoursWorked) {
        this.user = user;
        this.workDate = workDate;
        this.hoursWorked = hoursWorked;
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

    // Niestandardowa metoda toString, aby uniknąć problemów z lazy loading
    @Override
    public String toString() {
        return "WorkHours{" +
                "id=" + id +
                ", userId=" + (user != null ? user.getId() : null) +
                ", workDate=" + workDate +
                ", hoursWorked=" + hoursWorked +
                ", comment='" + comment + '\'' +
                '}';
    }
}