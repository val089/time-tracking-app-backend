package com.timetracking.mapper;

import com.timetracking.dto.RoleDTO;
import com.timetracking.entity.Role;
import org.mapstruct.Mapper;
import org.mapstruct.MappingConstants;

import java.util.List;
import java.util.Set;

@Mapper(componentModel = MappingConstants.ComponentModel.SPRING)
public interface RoleMapper {

    RoleDTO toDTO(Role role);

    Role toEntity(RoleDTO roleDTO);

    Set<RoleDTO> toDTOSet(Set<Role> roles);

    Set<Role> toEntitySet(Set<RoleDTO> roleDTOs);

    List<RoleDTO> toDTOList(List<Role> roles);

    List<Role> toEntityList(List<RoleDTO> roleDTOs);
}
