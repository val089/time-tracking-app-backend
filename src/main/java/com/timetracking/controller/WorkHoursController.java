package com.timetracking.controller;

import com.timetracking.dto.WorkHoursDTO;
import com.timetracking.dto.WorkHoursRequest;
import com.timetracking.entity.User;
import com.timetracking.entity.WorkHours;
import com.timetracking.repository.UserRepository;
import com.timetracking.repository.WorkHoursRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

//TODO: move functions to service layer for better separation of concerns
@RestController
@RequestMapping("/api/work-hours")
public class WorkHoursController {

    @Autowired
    private WorkHoursRepository workHoursRepository;
    
    @Autowired
    private UserRepository userRepository;

    @GetMapping
    public ResponseEntity<List<WorkHoursDTO>> getAllWorkHours() {
        List<WorkHours> workHours = workHoursRepository.findAll();
        
        // Konwersja encji na DTOs, aby uniknąć problemów z serializacją
        List<WorkHoursDTO> workHoursDTOs = workHours.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(workHoursDTOs);
    }
    
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<WorkHoursDTO>> getWorkHoursByUserId(@PathVariable Integer userId) {
        // Sprawdzenie czy użytkownik istnieje
        if (!userRepository.existsById(userId)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(List.of());
        }
        
        // Pobranie godzin pracy dla danego użytkownika
        List<WorkHours> workHours = workHoursRepository.findByUserId(userId);
        
        // Konwersja encji na DTOs
        List<WorkHoursDTO> workHoursDTOs = workHours.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
                
        return ResponseEntity.ok(workHoursDTOs);
    }
    
    @PostMapping
    public ResponseEntity<?> addWorkHours(@RequestBody WorkHoursRequest workHoursRequest) {
        // Sprawdzenie czy użytkownik istnieje
        Optional<User> userOptional = userRepository.findById(workHoursRequest.getUserId());
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User with id " + workHoursRequest.getUserId() + " not found");
        }
        
        User user = userOptional.get();
        
        // Utworzenie nowego wpisu godzin pracy
        WorkHours workHours = new WorkHours();
        workHours.setUser(user);
        workHours.setWorkDate(workHoursRequest.getWorkDate());
        workHours.setHoursWorked(workHoursRequest.getHoursWorked());
        workHours.setComment(workHoursRequest.getComment());
        
        // Zapisanie w bazie danych
        WorkHours savedWorkHours = workHoursRepository.save(workHours);
        
        return ResponseEntity.status(HttpStatus.CREATED).body(convertToDTO(savedWorkHours));
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<?> updateWorkHours(
            @PathVariable Integer id,
            @RequestBody WorkHoursRequest workHoursRequest) {
        
        // Sprawdzenie czy wpis godzin pracy istnieje
        Optional<WorkHours> workHoursOptional = workHoursRepository.findById(id);
        if (workHoursOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Work hours entry with id " + id + " not found");
        }
        
        // Sprawdzenie czy użytkownik istnieje
        Optional<User> userOptional = userRepository.findById(workHoursRequest.getUserId());
        if (userOptional.isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User with id " + workHoursRequest.getUserId() + " not found");
        }
        
        User user = userOptional.get();
        WorkHours workHours = workHoursOptional.get();
        
        // Aktualizacja danych
        workHours.setUser(user);
        workHours.setWorkDate(workHoursRequest.getWorkDate());
        workHours.setHoursWorked(workHoursRequest.getHoursWorked());
        workHours.setComment(workHoursRequest.getComment());
        
        // Zapisanie zmian
        WorkHours updatedWorkHours = workHoursRepository.save(workHours);
        
        return ResponseEntity.ok(convertToDTO(updatedWorkHours));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteWorkHours(@PathVariable Integer id) {
        // Sprawdzenie czy wpis godzin pracy istnieje
        if (!workHoursRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Work hours entry with id " + id + " not found");
        }
        
        // Usunięcie wpisu
        workHoursRepository.deleteById(id);
        
        return ResponseEntity.ok("Work hours entry with id " + id + " deleted successfully");
    }
    
    // Helper method to convert Entity to DTO
    // TODO: use here DozerMapper or MapStruct for better performance and maintainability
    private WorkHoursDTO convertToDTO(WorkHours workHours) {
        WorkHoursDTO dto = new WorkHoursDTO();
        dto.setId(workHours.getId());
        dto.setUserId(workHours.getUser().getId());
        dto.setUsername(workHours.getUser().getUsername());
        dto.setWorkDate(workHours.getWorkDate());
        dto.setHoursWorked(workHours.getHoursWorked());
        dto.setComment(workHours.getComment());
        dto.setCreatedAt(workHours.getCreatedAt());
        dto.setUpdatedAt(workHours.getUpdatedAt());
        return dto;
    }
}
