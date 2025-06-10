package com.timetracking.controller;

import com.timetracking.dto.WorkHoursDTO;
import com.timetracking.dto.WorkHoursRequest;
import com.timetracking.service.WorkHoursService;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/work-hours")
public class WorkHoursController {

    @Autowired
    private WorkHoursService workHoursService;

    @GetMapping
    @PreAuthorize("hasAnyAuthority('ROLE_USER', 'ROLE_ADMIN')")
    public ResponseEntity<List<WorkHoursDTO>> getAllWorkHours() {
        List<WorkHoursDTO> workHoursDTOs = workHoursService.getAllWorkHours();
        return ResponseEntity.ok(workHoursDTOs);
    }

    @GetMapping("/user/{userId}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or #userId == authentication.principal.id")
    public ResponseEntity<List<WorkHoursDTO>> getWorkHoursByUserId(@PathVariable Integer userId) {
        return workHoursService.getWorkHoursByUserId(userId)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                        .body(List.of()));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or #workHoursRequest.userId == authentication.principal.id")
    public ResponseEntity<?> addWorkHours(@RequestBody WorkHoursRequest workHoursRequest) {
        return workHoursService.addWorkHours(workHoursRequest)
        .<ResponseEntity<?>>map(dto -> ResponseEntity.status(HttpStatus.CREATED).body(dto))
        .orElseGet(() -> ResponseEntity.status(HttpStatus.NOT_FOUND)
                                       .body(workHoursService.getUserNotFoundMessage(workHoursRequest.getUserId())));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @workHoursSecurityCheck.checkWorkHoursAccess(#id)")
    public ResponseEntity<?> updateWorkHours(
            @PathVariable Integer id,
            @RequestBody WorkHoursRequest workHoursRequest) {

        return workHoursService.updateWorkHours(id, workHoursRequest)
            .<ResponseEntity<?>>map(ResponseEntity::ok)
            .orElseGet(() -> {
                // Sprawdzamy czy istnieje wpis godzin pracy
                if (!workHoursService.existsById(id)) {
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(workHoursService.getWorkHoursNotFoundMessage(id));
                } else {
                    // Jeśli wpis istnieje, to problem musi być z użytkownikiem
                    return ResponseEntity.status(HttpStatus.NOT_FOUND)
                            .body(workHoursService.getUserNotFoundMessage(workHoursRequest.getUserId()));
                }
            });
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('ROLE_ADMIN') or @workHoursSecurityCheck.checkWorkHoursAccess(#id)")
    public ResponseEntity<?> deleteWorkHours(@PathVariable Integer id) {
        boolean deleted = workHoursService.deleteWorkHours(id);

        if (deleted) {
            return ResponseEntity.ok("Work hours entry with id " + id + " deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(workHoursService.getWorkHoursNotFoundMessage(id));
        }
    }
}
