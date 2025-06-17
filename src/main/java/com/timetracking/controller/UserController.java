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

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Integer id) {
        User user = userService.getUserById(id);
        UserDTO userDTO = userMapper.toDTO(user);
        return ResponseEntity.ok(userDTO);
    }

    @PostMapping("/role/addtouser/{id}")
    public ResponseEntity<UserDTO> addRoleToUser(@PathVariable Integer id, @RequestBody Role role) {
        User updatedUser = userService.addRoleToUser(id, role.getName());
        UserDTO userDTO = userMapper.toDTO(updatedUser);
        return ResponseEntity.ok(userDTO);
    }

    @PostMapping("/role/deletefromuser/{id}")
    public ResponseEntity<UserDTO> deleteRoleFromUser(@PathVariable Integer id, @RequestBody Role role) {
        User updatedUser = userService.deleteRoleFromUser(id, role.getName());
        UserDTO userDTO = userMapper.toDTO(updatedUser);
        return ResponseEntity.ok(userDTO);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> editUser(@PathVariable Integer id, @RequestBody UserDTO userDetails) {
        User userEntity = userMapper.toEntity(userDetails);
        userEntity.setId(id);
        
        User updatedUser = userService.editUser(id, userEntity);
        UserDTO userDTO = userMapper.toDTO(updatedUser);
        return ResponseEntity.ok(userDTO);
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
