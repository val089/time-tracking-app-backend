package com.timetracking.repository;

import com.timetracking.entity.WorkHours;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WorkHoursRepository extends JpaRepository<WorkHours, Integer> {

    List<WorkHours> findByUserId(Integer userId);
}
