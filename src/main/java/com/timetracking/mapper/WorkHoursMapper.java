package com.timetracking.mapper;

import com.timetracking.dto.WorkHoursDTO;
import com.timetracking.entity.WorkHours;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface WorkHoursMapper {

    WorkHoursMapper INSTANCE = Mappers.getMapper(WorkHoursMapper.class);

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "username", source = "user.username")
    WorkHoursDTO toDTO(WorkHours workHours);

    List<WorkHoursDTO> toDTOList(List<WorkHours> workHoursList);

    @Mapping(target = "user", ignore = true)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    WorkHours toEntity(WorkHoursDTO workHoursDTO);
}
