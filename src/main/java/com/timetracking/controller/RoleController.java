package com.timetracking.controller;

import com.timetracking.entity.Role;
import com.timetracking.service.RoleService;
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

    @GetMapping
    public ResponseEntity<List<Role>> getAllRoles() {
        List<Role> roles = roleService.getAllRoles();;
        return ResponseEntity.ok(roles);
    }

    @PostMapping
    public ResponseEntity<?> saveRole(@RequestBody Role role) {
        Role savedRole = roleService.saveRole(role);

        if (savedRole == null) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Role with name " + role.getName() + " already exists");
        }

        return ResponseEntity.ok(savedRole);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Integer id) {
        boolean deleted = roleService.deleteRole(id);

        if (deleted) {
            return ResponseEntity.ok("Role with id " + id + " deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("Role with id " + id + " not found");
        }
    }
}
