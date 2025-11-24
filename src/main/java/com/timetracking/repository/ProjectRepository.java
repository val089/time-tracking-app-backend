package com.timetracking.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.timetracking.entity.Project;

import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Repository;

@Repository
public interface ProjectRepository extends JpaRepository<Project, Long> {
// Spring automatycznie generuje SQL:

 List<Project> findByIsActive(Boolean isActive);
 // SELECT * FROM projects WHERE is_active = true/false

 List<Project> findByNameContainingIgnoreCase(String name);
 // SELECT * FROM projects WHERE UPPER(name) LIKE UPPER('%tracking%')

 List<Project> findByStartDateBetween(LocalDate start, LocalDate end);
 // SELECT * FROM projects WHERE start_date BETWEEN :start AND :end

 List<Project> findByIsActiveOrderByStartDateDesc(Boolean isActive);
 // SELECT * FROM projects WHERE is_active = true/false ORDER BY start_date DESC
}