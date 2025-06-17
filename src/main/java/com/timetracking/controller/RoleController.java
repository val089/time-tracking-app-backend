package com.timetracking.controller;

import com.timetracking.dto.RoleDTO;
import com.timetracking.entity.Role;
import com.timetracking.mapper.RoleMapper;
import com.timetracking.service.RoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;


@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleService roleService;
    
    @Autowired
    private RoleMapper roleMapper;

    @GetMapping
    public ResponseEntity<List<RoleDTO>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();
        List<RoleDTO> roleDTOs = roleMapper.toDTOList(roles);
        return ResponseEntity.ok(roleDTOs);
    }

    @PostMapping
    public ResponseEntity<RoleDTO> saveRole(@RequestBody RoleDTO roleDTO) {
        Role roleEntity = roleMapper.toEntity(roleDTO);
        Role savedRole = roleService.saveRole(roleEntity);
        RoleDTO savedRoleDTO = roleMapper.toDTO(savedRole);
        return ResponseEntity.ok(savedRoleDTO);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteRole(@PathVariable Integer id) {
        roleService.deleteRole(id);
        return ResponseEntity.ok("Role with id " + id + " deleted successfully");
    }
}
