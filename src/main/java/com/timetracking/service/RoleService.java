package com.timetracking.service;

import com.timetracking.entity.Role;
import com.timetracking.repository.RoleRepository;
import com.timetracking.security.ERole;

import lombok.extern.slf4j.Slf4j;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
public class RoleService {

    @Autowired
    private RoleRepository roleRepository;

    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    public Role findById(Integer id) {
        return roleRepository.findById(id).orElse(null);
    }

    public Role saveRole(Role role) {
        Boolean existsByName  = roleRepository.existsByName(role.getName());

        if(existsByName) {
            log.warn("Role with name {} already exists", role.getName());
            return null; // or throw an exception
        }

        log.info("Saving new role {} to the database", role.getName());
        return roleRepository.save(role);
    }

    public boolean deleteRole(Integer id) {
        Role role = roleRepository.findById(id).orElse(null);

        if (role == null) {
            log.warn("Role with id {} not found for deletion", id);
            return false;
        }
        
        // Prevent deletion of ROLE_ADMIN and ROLE_USER
        if (ERole.ROLE_ADMIN.name().equals(role.getName()) || ERole.ROLE_USER.name().equals(role.getName())) {
            log.warn("Attempted to delete a protected role: {}", role.getName());
            return false;
        }

        log.info("Deleting role with id: {} and name: {}", id, role.getName());
        roleRepository.deleteById(id);

        return true;
    }
}