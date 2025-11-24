package com.timetracking.controller;

import com.timetracking.dto.ProjectDTO;
import com.timetracking.dto.ProjectRequest;
import com.timetracking.service.ProjectService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController  // Spring pozna jako REST endpoint
@RequestMapping("/api/projects")  // Base URL dla wszystkich endpointów
@RequiredArgsConstructor  // Lombok wstrzyknie ProjectService
public class ProjectController {

    // Dependency Injection - to wzorzec projektowy polegający na wstrzykiwaniu zależności do obiektu zamiast tworzenia ich bezpośrednio w jego wnętrzu.
    // Innymi słowy: klasa nie tworzy sama potrzebnych obiektów, tylko dostaje je z zewnątrz (np. przez konstruktor, metodę albo setter).
    private final ProjectService projectService;  // Immutable, required

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<ProjectDTO>> getAllProjects() {
        List<ProjectDTO> projects = projectService.getAllProjects();
        return ResponseEntity.ok(projects);
    }

    @PostMapping // dla HTTP POST
    // @RequestBody - dla JSON w request body
    // @Valid (Validation) - Spring automatycznie waliduje @NotBlank, @Size z ProjectRequest
    // @Valid @RequestBody            // JSON validation + deserialization 
    public ResponseEntity<ProjectDTO> createProject(@Valid @RequestBody ProjectRequest projectRequest) {
        ProjectDTO createdProject = projectService.createProject(projectRequest);

        // ResponseEntity.status(HttpStatus.CREATED) - HTTP 201
        return ResponseEntity.status(HttpStatus.CREATED).body(createdProject);
    }

    @DeleteMapping("/{projectId}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteProject(@PathVariable Long projectId) {
        projectService.deleteProject(projectId);
        return ResponseEntity.noContent().build();
    }
}
