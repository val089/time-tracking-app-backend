package com.timetracking.controller;

import com.timetracking.dto.UserDTO;
import com.timetracking.entity.Role;
import com.timetracking.entity.User;
import com.timetracking.mapper.UserMapper;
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
    
    @Autowired
    private UserMapper userMapper;

    @GetMapping
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<User> users = userService.getAllUsers();
        List<UserDTO> userDTOs = userMapper.toDTOList(users);
        return ResponseEntity.ok(userDTOs);
    }

    @PostMapping("/role/addtouser/{id}")
    public ResponseEntity<?> addRoleToUser(@PathVariable Integer id, @RequestBody Role role) {
        try {
            User updatedUser = userService.addRoleToUser(id, role.getName());
            UserDTO userDTO = userMapper.toDTO(updatedUser);
            return ResponseEntity.ok(userDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Błąd: " + e.getMessage());
        }
    }

    @PostMapping("/role/deletefromuser/{id}")
    public ResponseEntity<?> deleteRoleFromUser(@PathVariable Integer id, @RequestBody Role role) {
        try {
            User updatedUser = userService.deleteRoleFromUser(id, role.getName());
            UserDTO userDTO = userMapper.toDTO(updatedUser);
            return ResponseEntity.ok(userDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Błąd: " + e.getMessage());
        }
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> editUser(@PathVariable Integer id, @RequestBody UserDTO userDetails) {
        try {
            // Konwertuj DTO na Entity
            User userEntity = userMapper.toEntity(userDetails);
            userEntity.setId(id); // Upewnij się, że ID jest ustawione
            
            User updatedUser = userService.editUser(id, userEntity);
            UserDTO userDTO = userMapper.toDTO(updatedUser);
            return ResponseEntity.ok(userDTO);
        } catch (RuntimeException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body("Błąd: " + e.getMessage());
        }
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
