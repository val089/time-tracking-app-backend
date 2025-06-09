package com.timetracking.service;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
// import org.springframework.http.HttpStatus;
// import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import com.timetracking.entity.Role;
import com.timetracking.entity.User;
import com.timetracking.repository.RoleRepository;
import com.timetracking.repository.UserRepository;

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

    public Role saveRole(Role role) {
        log.info("Saving new role {} to the database", role.getName());
        return roleRepository.save(role);
    }

    public User addRoleToUser(Integer id, String roleName) {
        log.info("Adding role {} to user id {}", roleName, id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with id {} not found" + id));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found with name: " + roleName));
        user.getRoles().add(role);
        return userRepository.save(user);
    }

    public User deleteRoleFromUser(Integer id, String roleName) {
        log.info("Deleting role {} from user id {}", roleName, id);
        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User with id {} not found" + id));
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new RuntimeException("Role not found with name: " + roleName));
        user.getRoles().remove(role);
        return userRepository.save(user);
    }

    public User getUserByUsername(String username) {
    log.info("Fetching user by username: {}", username);
        return userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found with username: " + username));
    }

    public User editUser(Integer id, User userDetails) {

        log.info("Editing user with id: {}", id);

        User user = userRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found with id: " + id));

        user.setUsername(userDetails.getUsername());
        user.setEmail(userDetails.getEmail());

        return userRepository.save(user);
    }

    public boolean deleteUser(Integer id) {

        if (!userRepository.existsById(id)) {
            return false;
        }

        log.info("Deleting user with id: {}", id);
        userRepository.deleteById(id);

        return true;

    }
}
