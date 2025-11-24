package com.timetracking.service;

import com.timetracking.dto.ProjectDTO;
import com.timetracking.dto.ProjectRequest;
import com.timetracking.entity.Project;
import com.timetracking.exception.EntityNotFoundException;
import com.timetracking.mapper.ProjectMapper;
import com.timetracking.repository.ProjectRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

// cała logika biznesowa związana z zarządzaniem projektami

@Service
@RequiredArgsConstructor
@Transactional
public class ProjectService {

    private final ProjectRepository projectRepository;
    private final ProjectMapper projectMapper;

    public List<ProjectDTO> getAllProjects() {
        List<Project> projects = projectRepository.findAll();
        return projectMapper.toDTO(projects);
    }

    public ProjectDTO createProject(ProjectRequest request) {
        Project project = projectMapper.toEntity(request);
        Project savedProject = projectRepository.save(project);
        return projectMapper.toDTO(savedProject);

        // 1. projectMapper.toEntity(request)
        // WEJŚCIE - JSON z Postman:
        // ProjectRequest request = {
        //     "name": "My Project",
        //     "description": "Test project",
        //     "startDate": "2025-09-29",
        //     "isActive": true
        // }
        // MAPSTRUCT KONWERTUJE:
        // Project project = {
        //     id: null,           // @Mapping(target = "id", ignore = true)
        //     name: "My Project", // Automatycznie zmapowane
        //     description: "Test project",
        //     startDate: LocalDate.of(2025, 9, 29),
        //     isActive: true,
        //     createdAt: null,    // @Mapping(target = "createdAt", ignore = true)  
        //     updatedAt: null     // @Mapping(target = "updatedAt", ignore = true)
        // }
        //
        // Dlaczego konwertujemy?
        // ✅ ProjectRequest ma tylko pola od użytkownika
        // ✅ Project Entity ma pola potrzebne dla bazy danych
        // ✅ MapStruct automatycznie mapuje pola o tych samych nazwach

        // 2. projectRepository.save(project)
        // JPA/HIBERNATE WYKONUJE:
        //// 1. @PrePersist callback:
        // project.onCreate(); // Ustawia createdAt = now(), updatedAt = now()
        //// 2. SQL INSERT:
        // INSERT INTO projects (name, description, start_date, is_active, created_at, updated_at) 
        // VALUES ('My Project', 'Test project', '2025-09-29', true, '2025-09-29 10:30:00', '2025-09-29 10:30:00');
        //// 3. ZWRACA Entity z wygenerowanym ID:
        // Project savedProject = {
        //     id: 1,              // ← WYGENEROWANE przez bazę!
        //     name: "My Project",
        //     description: "Test project",
        //     startDate: LocalDate.of(2025, 9, 29),
        //     isActive: true,
        //     createdAt: LocalDateTime.now(),  // ← USTAWIONE przez @PrePersist!
        //     updatedAt: LocalDateTime.now()   // ← USTAWIONE przez @PrePersist!
        // }
        // Dlaczego zapisujemy?
        // ✅ Persistence - dane trafiają do bazy PostgreSQL
        // ✅ ID generation - baza generuje unikalny klucz główny
        // ✅ Lifecycle callbacks - @PrePersist ustawia timestamps
        // ✅ Validation - JPA sprawdza constrainty (@NotNull, @Size)

        // 3. projectMapper.toDTO(savedProject)
        // MAPSTRUCT KONWERTUJE Entity → DTO:
        // ProjectDTO dto = {
        //     id: 1,              // ← Teraz mamy ID!
        //     name: "My Project",
        //     description: "Test project", 
        //     startDate: LocalDate.of(2025, 9, 29),
        //     endDate: null,
        //     isActive: true,
        //     createdAt: LocalDateTime.now(),  // ← Timestamps z bazy!
        //     updatedAt: LocalDateTime.now()
        // }
        // JACKSON KONWERTUJE DTO → JSON:
        // {
        // "id": 1,
        // "name": "My Project",
        // "description": "Test project",
        // "startDate": "2025-09-29",
        // "endDate": null,
        // "isActive": true,
        // "createdAt": "2025-09-29T10:30:00",
        // "updatedAt": "2025-09-29T10:30:00"
        // }
        //
        // Dlaczego konwertujemy z powrotem?
        // ✅ Kompletne dane - DTO ma ID i timestamps z bazy
        // ✅ Consistent API - zawsze zwracamy DTO, nie Entity
        // ✅ Client feedback - klient widzi co dokładnie zostało zapisane
        // ✅ Security - DTO filtruje wrażliwe pola

        // Cały przepływ danych:
        // 1. CLIENT (Postman)
        // ↓ POST /api/projects + JSON
        // 2. CONTROLLER (@RequestBody ProjectRequest)
        // ↓ projectService.createProject(request)
        // 3. SERVICE (Business Logic)
        // ↓ projectMapper.toEntity(request)
        // 4. MAPPER (ProjectRequest → Project Entity)
        // ↓ projectRepository.save(project)
        // 5. REPOSITORY/JPA (@PrePersist + SQL INSERT)
        // ↓ return Project with ID + timestamps
        // 6. SERVICE (projectMapper.toDTO(savedProject))
        // ↓ return ProjectDTO
        // 7. CONTROLLER (ResponseEntity.status(201).body(dto))
        // ↓ HTTP 201 + JSON
        // 8. CLIENT (Response with complete project data)
    }

    public void deleteProject(Long projectId) {
        if (!projectRepository.existsById(projectId)) {
            throw new EntityNotFoundException("Project with id " + projectId + " not found");
        }
        projectRepository.deleteById(projectId);
    }
}


// 1. @Service
// Co to jest:

// Spring Stereotype - oznacza klasę jako komponent biznesowy
// Spring automatycznie tworzy instancję (bean) tej klasy
// Dependency Injection - można wstrzyknąć do innych klas

// Dlaczego używamy:
// Spring automatycznie tworzy:
// ProjectService projectService = new ProjectService(projectRepository, projectMapper);

// // I możesz użyć w Controller:
// @RestController
// public class ProjectController {
//     private final ProjectService projectService; // Spring wstrzyknie automatycznie
// }

// Alternatywy:

// @Component - ogólny komponent
// @Repository - warstwa dostępu do danych
// @Controller - warstwa web
// @Service - logika biznesowa ← Twój przypadek

// 2. @RequiredArgsConstructor
// Co robi Lombok:
// TY PISZESZ:
// private final ProjectRepository projectRepository;
// private final ProjectMapper projectMapper;

// LOMBOK GENERUJE:
// public ProjectService(ProjectRepository projectRepository, ProjectMapper projectMapper) {
//     this.projectRepository = projectRepository;
//     this.projectMapper = projectMapper;
// }

// STARY SPOSÓB (nie zalecany):
// @Autowired
// private ProjectRepository projectRepository;

// // NOWY SPOSÓB (zalecany):
// private final ProjectRepository projectRepository; // final = immutable + required

// Zalety:

// ✅ Immutable - nie można zmienić po stworzeniu
// ✅ Constructor Injection - zalecane przez Spring
// ✅ Required - aplikacja nie uruchomi się bez dependencies
// ✅ Testable - łatwe mockowanie w testach

//  3. @Transactional
// Co to znaczy:

// Database Transaction - operacje bazodanowe w jednej transakcji
// ACID properties - Atomicity, Consistency, Isolation, Durability

// Jak to działa:
// public void someMethod() {
//     // BEGIN TRANSACTION
//     projectRepository.save(project1);
//     projectRepository.save(project2);
//     // Jeśli coś pójdzie nie tak → ROLLBACK
//     // Jeśli wszystko OK → COMMIT

// Kiedy używać:

// ✅ Write operations - save, update, delete
// ✅ Multiple operations - które muszą się udać razem
// ⚠️ Read operations - opcjonalne, ale często używane

// Problem - jeśli druga operacja nie powiedzie się:
// projectRepository.save(project1); // ✅ Zapisane
// userRepository.save(user);        // ❌ Błąd - ale project1 już zapisany!

// Z @Transactional:
// @Transactional
// public void createProjectWithUser() {
//     projectRepository.save(project1); // Pending...
//     userRepository.save(user);        // Pending...
//     // Jeśli błąd → ROLLBACK (project1 nie zostanie zapisany)
//     // Jeśli OK → COMMIT (oba zapisane)
// }

// -----------------------------------------
// Dlaczego projectMapper.toDTO(projects)?

// To jest kluczowy koncept w architekturze aplikacji!
// 1. Separacja warstw (Layered Architecture):

// 🌐 CONTROLLER LAYER    ← ProjectDTO (JSON dla klienta)
//        ⬇️ ⬆️
// 🔧 SERVICE LAYER       ← Entity ↔ DTO conversion
//        ⬇️ ⬆️  
// 🗄️ REPOSITORY LAYER    ← Project Entity (baza danych)

// 2. Entity vs DTO - dlaczego nie wysyłamy Entity?
// Project Entity (do bazy danych):
// @Entity
// public class Project {
//     private Long id;
//     private String name;
//     private LocalDateTime createdAt;    // Może mieć @JsonIgnore
//     private LocalDateTime updatedAt;    // Może mieć metadata JPA
    
//     @PrePersist  // JPA callbacks
//     @PreUpdate   // Hibernate metadata
//     // Relacje z innymi tabelami...
// }

// ProjectDTO (do API/JSON):
// public class ProjectDTO {
//     private Long id;
//     private String name;
//     private LocalDateTime createdAt;  // Czyste, bez JPA metadata
//     private LocalDateTime updatedAt;  // Formatowane dla JSON
//     // Bez JPA adnotacji, callbacks, relacji...
// }

// 3. Korzyści z mapowania Entity → DTO:
// 🔒 Bezpieczeństwo:
// Entity może mieć wrażliwe dane:
// public class User {
//     private String password;  // NIE WYSYŁAJ!
//     private String email;     // Może nie dla wszystkich
// }

// // DTO - tylko bezpieczne dane:
// public class UserDTO {
//     private String username;  // Tylko publiczne informacje
//     private String firstName;
// }

// // Entity - wszystkie pola z bazy:
// Project entity = { id: 1, name: "Project", internalNotes: "Secret", ... }

// // DTO - tylko potrzebne dla klienta:
// ProjectDTO dto = { id: 1, name: "Project" }  // Bez internalNotes

// 📱 Format dla klienta:
// Entity - typy bazodanowe:
// private LocalDateTime createdAt;

// // DTO - format przyjazny dla frontendu:
// private String createdAt = "2025-09-28T10:30:00";  // ISO format

// 4. Jak działa mapowanie:
// 1. Repository zwraca Entity z bazy danych:
// List<Project> projects = projectRepository.findAll();
// [Project{id=1, name="Project 1", createdAt=2025-09-28T10:30:00, ...}, ...]

// 2. Mapper konwertuje Entity → DTO:
// List<ProjectDTO> dtos = projectMapper.toDTO(projects);
// [ProjectDTO{id=1, name="Project 1", createdAt=2025-09-28T10:30:00}, ...]

// 3. Controller wysyła DTO jako JSON:
// [{"id": 1, "name": "Project 1", "createdAt": "2025-09-28T10:30:00"}, ...]
