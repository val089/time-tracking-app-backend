package com.timetracking.repository;

import com.timetracking.entity.User;
import com.timetracking.entity.WorkHours;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkHoursRepository extends JpaRepository<WorkHours, Integer> {
    
    List<WorkHours> findByUserId(Integer userId);
    
    Page<WorkHours> findByUserId(Integer userId, Pageable pageable);
    
    List<WorkHours> findByUser(User user);
    
    Page<WorkHours> findByUser(User user, Pageable pageable);
    
    List<WorkHours> findByUserIdAndWorkDateBetween(Integer userId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT wh FROM WorkHours wh WHERE wh.user.id = :userId AND wh.workDate BETWEEN :startDate AND :endDate")
    List<WorkHours> findWorkHoursForUserInDateRange(
            @Param("userId") Integer userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
    
    @Query("SELECT SUM(wh.hoursWorked) FROM WorkHours wh WHERE wh.user.id = :userId AND wh.workDate BETWEEN :startDate AND :endDate")
    Double getTotalHoursForUserInDateRange(
            @Param("userId") Integer userId,
            @Param("startDate") LocalDate startDate,
            @Param("endDate") LocalDate endDate);
}
