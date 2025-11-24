package com.timetracking.repository;

import com.timetracking.entity.User;
import com.timetracking.entity.WorkHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkHoursRepository extends JpaRepository<WorkHours, Integer> {

    List<WorkHours> findByUserId(Integer userId);
    
    List<WorkHours> findByUserAndWorkDateBetween(User user, LocalDate startDate, LocalDate endDate);
    
    List<WorkHours> findByWorkDateBetween(LocalDate startDate, LocalDate endDate);
}
