package com.timetracking.controller;

import com.timetracking.dto.RoleDTO;
import com.timetracking.entity.Role;
import com.timetracking.mapper.RoleMapper;
import com.timetracking.service.RoleService;
import com.timetracking.security.ERole;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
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
    public ResponseEntity<?> saveRole(@RequestBody RoleDTO roleDTO) {
        try {
            Role roleEntity = roleMapper.toEntity(roleDTO);
            Role savedRole = roleService.saveRole(roleEntity);

            if (savedRole == null) {
                return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                        .body("Role with name " + roleDTO.getName() + " already exists");
            }

            RoleDTO savedRoleDTO = roleMapper.toDTO(savedRole);
            return ResponseEntity.ok(savedRoleDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Błąd: " + e.getMessage());
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Integer id) {
        Role role = roleService.findById(id);
        
        if (role == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Role with id " + id + " not found");
        }
        
        // Check if the role is ROLE_ADMIN or ROLE_USER
        if (ERole.ROLE_ADMIN.name().equals(role.getName()) || ERole.ROLE_USER.name().equals(role.getName())) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Cannot delete protected role: " + role.getName());
        }
        
        boolean deleted = roleService.deleteRole(id);
        
        if (deleted) {
            return ResponseEntity.ok("Role with id " + id + " deleted successfully");
        } else {
            // This should not happen as we've already checked if role exists
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body("Failed to delete role with id " + id);
        }
    }
}
