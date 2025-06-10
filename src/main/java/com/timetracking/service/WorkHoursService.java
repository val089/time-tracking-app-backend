package com.timetracking.service;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import com.timetracking.dto.WorkHoursDTO;
import com.timetracking.dto.WorkHoursRequest;
import com.timetracking.entity.User;
import com.timetracking.entity.WorkHours;
import com.timetracking.repository.UserRepository;
import com.timetracking.repository.WorkHoursRepository;
import com.timetracking.security.SecurityUtils;

@Service
public class WorkHoursService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private WorkHoursRepository workHoursRepository;

    public List<WorkHoursDTO> getAllWorkHours() {
        // Sprawdzamy czy użytkownik jest administratorem
        if (SecurityUtils.isAdmin()) {
            // Administrator widzi wszystkie wpisy
            List<WorkHours> workHours = workHoursRepository.findAll();
            return workHours.stream().map(this::convertToDTO).collect(Collectors.toList());
        } else {
            // Zwykły użytkownik widzi tylko swoje wpisy
            Integer currentUserId = SecurityUtils.getCurrentUserId();
            if (currentUserId == null) {
                throw new AccessDeniedException("Nie jesteś zalogowany");
            }
            
            List<WorkHours> workHours = workHoursRepository.findByUserId(currentUserId);
            return workHours.stream().map(this::convertToDTO).collect(Collectors.toList());
        }
    }

    public Optional<List<WorkHoursDTO>> getWorkHoursByUserId(Integer userId) {
        // Sprawdzenie czy użytkownik istnieje
        if (!userRepository.existsById(userId)) {
            return Optional.empty(); // User not found
        }

        // Sprawdzenie uprawnień - zwykły użytkownik może przeglądać tylko swoje godziny pracy
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && !userId.equals(currentUserId)) {
            throw new AccessDeniedException("Nie masz dostępu do godzin pracy innego użytkownika");
        }

        // Pobranie godzin pracy dla danego użytkownika
        List<WorkHours> workHours = workHoursRepository.findByUserId(userId);

        List<WorkHoursDTO> workHoursDTOs = workHours.stream()
        .map(this::convertToDTO)
        .collect(Collectors.toList());

        return Optional.of(workHoursDTOs);
    }

    public Optional<WorkHoursDTO> addWorkHours(WorkHoursRequest request) {
        // Sprawdzenie czy użytkownik istnieje
        Optional<User> userOptional = userRepository.findById(request.getUserId());
        if (userOptional.isEmpty()) {
            return Optional.empty(); // User not found
        }

        User user = userOptional.get();
        
        // Sprawdzenie uprawnień - zwykły użytkownik może dodać wpisy tylko dla siebie
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        if (!SecurityUtils.isAdmin() && !request.getUserId().equals(currentUserId)) {
            throw new AccessDeniedException("Nie możesz dodać godzin pracy dla innego użytkownika");
        }

        // Utworzenie nowego wpisu godzin pracy
        WorkHours workHours = new WorkHours();
        workHours.setUser(user);
        workHours.setWorkDate(request.getWorkDate());
        workHours.setHoursWorked(request.getHoursWorked());
        workHours.setComment(request.getComment());

        // Zapisanie w bazie danych
        WorkHours saved = workHoursRepository.save(workHours);

        return Optional.of(convertToDTO(saved));
    }

    public Optional<WorkHoursDTO> updateWorkHours(Integer id, WorkHoursRequest request) {
        // Sprawdzenie czy wpis godzin pracy istnieje
        Optional<WorkHours> workHoursOptional = workHoursRepository.findById(id);
        if (workHoursOptional.isEmpty()) {
            return Optional.empty(); // Work hours entry not found
        }

        // Sprawdzenie czy użytkownik istnieje
        Optional<User> userOptional = userRepository.findById(request.getUserId());
        if (userOptional.isEmpty()) {
            return Optional.empty(); // User not found
        }

        User user = userOptional.get();
        WorkHours workHours = workHoursOptional.get();
        
        // Sprawdzenie uprawnień
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        
        // Sprawdzenie czy użytkownik ma uprawnienia do edycji tego wpisu godzin pracy
        if (!SecurityUtils.isAdmin()) {
            // Zwykły użytkownik może edytować tylko swoje wpisy
            if (!workHours.getUser().getId().equals(currentUserId)) {
                throw new AccessDeniedException("Nie możesz edytować cudzych godzin pracy");
            }
            
            // Zwykły użytkownik nie może zmienić przypisania wpisu do innego użytkownika
            if (!request.getUserId().equals(currentUserId)) {
                throw new AccessDeniedException("Nie możesz przypisać godzin pracy innemu użytkownikowi");
            }
        }

        // Aktualizacja danych
        workHours.setUser(user);
        workHours.setWorkDate(request.getWorkDate());
        workHours.setHoursWorked(request.getHoursWorked());
        workHours.setComment(request.getComment());

        // Zapisanie zmian
        WorkHours updatedWorkHours = workHoursRepository.save(workHours);

        return Optional.of(convertToDTO(updatedWorkHours));
    }

    public boolean deleteWorkHours(Integer id) {
        // Sprawdzenie czy wpis godzin pracy istnieje
        Optional<WorkHours> workHoursOptional = workHoursRepository.findById(id);
        if (workHoursOptional.isEmpty()) {
            return false; // Work hours entry not found
        }
        
        WorkHours workHours = workHoursOptional.get();
        
        // Sprawdzenie uprawnień - zwykły użytkownik może usuwać tylko swoje wpisy
        if (!SecurityUtils.isAdmin()) {
            Integer currentUserId = SecurityUtils.getCurrentUserId();
            if (!workHours.getUser().getId().equals(currentUserId)) {
                throw new AccessDeniedException("Nie możesz usunąć cudzych godzin pracy");
            }
        }

        // Usunięcie wpisu
        workHoursRepository.deleteById(id);

        return true;
    }

    /**
     * Sprawdza czy wpis godzin pracy o podanym ID istnieje
     * @param id ID wpisu godzin pracy
     * @return true jeśli wpis istnieje, false w przeciwnym przypadku
     */
    public boolean existsById(Integer id) {
        return workHoursRepository.existsById(id);
    }

    /**
     * Zwraca komunikat błędu dla nieistniejącego wpisu godzin pracy
     * @param id ID wpisu godzin pracy
     * @return komunikat błędu
     */
    public String getWorkHoursNotFoundMessage(Integer id) {
        return "Work hours entry with id " + id + " not found";
    }

    /**
     * Zwraca komunikat błędu dla nieistniejącego użytkownika
     * @param userId ID użytkownika
     * @return komunikat błędu
     */
    public String getUserNotFoundMessage(Integer userId) {
        return "User with id " + userId + " not found";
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
