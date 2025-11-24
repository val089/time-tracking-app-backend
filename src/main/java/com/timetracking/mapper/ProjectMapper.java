package com.timetracking.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingConstants;
import org.mapstruct.MappingTarget;

import com.timetracking.dto.ProjectDTO;
import com.timetracking.dto.ProjectRequest;
import com.timetracking.entity.Project;

// ProjectMapper do konwersji między Entity ↔ DTO ↔ Request:

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface ProjectMapper {
// Entity -> DTO - automatyczne mapowanie wszystkich pól (dla response)
    ProjectDTO toDTO(Project project);

// Request -> Entity - ignorowanie pól generowanych przez system (dlla create)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Project toEntity(ProjectRequest request);

    List<ProjectDTO> toDTO(List<Project> projects);

    // Update Entity from Request (dla update)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    // To pozwala na aktualizację istniejącej encji bez tworzenia nowej.
    void updateEntityFromRequest(ProjectRequest request, @MappingTarget Project project);
}