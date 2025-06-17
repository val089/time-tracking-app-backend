package com.timetracking.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.timetracking.entity.Role;
import com.timetracking.entity.User;
import com.timetracking.exception.BusinessRuleViolationException;
import com.timetracking.exception.EntityNotFoundException;
import com.timetracking.repository.RoleRepository;
import com.timetracking.repository.UserRepository;
import com.timetracking.security.ERole;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private RoleRepository roleRepository;

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public User addRoleToUser(Integer id, String roleName) {
        User user = userRepository.findById(id)
        .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));

        boolean isRoleExistsInUser = user.getRoles().stream()
                .anyMatch(role -> role.getName().equals(roleName));

        if (isRoleExistsInUser) {
            throw new BusinessRuleViolationException("Role '" + roleName + "' already exists for user with id " + id);
        }

        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new EntityNotFoundException("Role with name '" + roleName + "' not found"));
        user.getRoles().add(role);
        return userRepository.save(user);
    }

    public User deleteRoleFromUser(Integer id, String roleName) {
        if (ERole.ROLE_ADMIN.name().equals(roleName) || ERole.ROLE_USER.name().equals(roleName)) {
            log.warn("Attempted to delete a protected role: {}", roleName);
            throw new BusinessRuleViolationException("Cannot delete protected role: " + roleName);
        }

        log.info("Deleting role {} from user id {}", roleName, id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new EntityNotFoundException("Role with name '" + roleName + "' not found"));
        user.getRoles().remove(role);
        return userRepository.save(user);
    }

    public User getUserById(Integer id) {
        log.info("Fetching user by id: {}", id);
        return userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));
    }

    public User editUser(Integer id, User userDetails) {

        log.info("Editing user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("User with id " + id + " not found"));

        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());

        return userRepository.save(user);
    }

    public void deleteUser(Integer id) {
        if (!userRepository.existsById(id)) {
            throw new EntityNotFoundException("User with id " + id + " not found");
        }

        log.info("Deleting user with id: {}", id);
        userRepository.deleteById(id);
    }

}
