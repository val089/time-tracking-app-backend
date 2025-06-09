package com.timetracking.service;

import com.timetracking.entity.Role;
import com.timetracking.repository.RoleRepository;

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

        if (!roleRepository.existsById(id)) {
            return false;
        }

        log.info("Deleting role with id: {}", id);
        roleRepository.deleteById(id);

        return true;

    }
}