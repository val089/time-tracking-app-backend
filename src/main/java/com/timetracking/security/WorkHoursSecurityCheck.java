package com.timetracking.security;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import com.timetracking.entity.WorkHours;
import com.timetracking.repository.WorkHoursRepository;

/**
 * Komponent obsługujący sprawdzanie uprawnień dostępu do wpisów godzin pracy.
 * Wykorzystywany przez adnotacje @PreAuthorize do dynamicznego sprawdzania uprawnień.
 */
@Component("workHoursSecurityCheck")
public class WorkHoursSecurityCheck {

    @Autowired
    private WorkHoursRepository workHoursRepository;

    /**
     * Sprawdza czy zalogowany użytkownik ma dostęp do wpisu godzin pracy.
     * 
     * @param workHoursId ID wpisu godzin pracy
     * @return true jeśli zalogowany użytkownik jest właścicielem wpisu, false w przeciwnym przypadku
     */
    public boolean checkWorkHoursAccess(Integer workHoursId) {
        // Pobierz ID zalogowanego użytkownika
        Integer currentUserId = SecurityUtils.getCurrentUserId();
        if (currentUserId == null) {
            return false;
        }
        
        // Pobierz wpis godzin pracy
        Optional<WorkHours> workHoursOptional = workHoursRepository.findById(workHoursId);
        if (workHoursOptional.isEmpty()) {
            return false;
        }
        
        // Sprawdź czy zalogowany użytkownik jest właścicielem wpisu
        WorkHours workHours = workHoursOptional.get();
        return workHours.getUser().getId().equals(currentUserId);
    }
}
