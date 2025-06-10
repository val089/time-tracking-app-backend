package com.timetracking.controller;

import com.timetracking.entity.Role;
import com.timetracking.entity.User;
import com.timetracking.service.UserService;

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
import org.springframework.web.bind.annotation.PutMapping;




@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping
    public ResponseEntity<List<User>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }

    @PostMapping("/role/addtouser/{id}")
    public ResponseEntity<User> addRoleToUser(@PathVariable Integer id, @RequestBody Role role) {
        User updatedUser = userService.addRoleToUser(id, role.getName());
        return ResponseEntity.ok(updatedUser);
    }

    @PostMapping("/role/deletefromuser/{id}")
    public ResponseEntity<User> deleteRoleFromUser(@PathVariable Integer id, @RequestBody Role role) {
        User updatedUser = userService.deleteRoleFromUser(id, role.getName());
        return ResponseEntity.ok(updatedUser);
    }

    @PutMapping("/{id}")
    public String editUser(@PathVariable Integer id, @RequestBody User userDetails) {
        User updatedUser = userService.editUser(id, userDetails);
        return "User with id " + id + " updated successfully: " + updatedUser;
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Integer id) {
        boolean deleted = userService.deleteUser(id);

        if (deleted) {
            return ResponseEntity.ok("User with id " + id + " deleted successfully");
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("User with id " + id + " not found");
        }
    }
}
