
package com.tirth.TaskManagementBackendApp.controllers;

import com.tirth.TaskManagementBackendApp.dtos.LoginRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.LoginResponseDTO;
import com.tirth.TaskManagementBackendApp.dtos.UserRequestDTO;
import com.tirth.TaskManagementBackendApp.dtos.UserResponseDTO;
import com.tirth.TaskManagementBackendApp.services.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    // Register a new user
    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        UserResponseDTO response = userService.register(userRequestDTO);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    // Login user
    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@Valid @RequestBody LoginRequestDTO loginRequestDTO) {
        LoginResponseDTO response = userService.login(loginRequestDTO);
        return ResponseEntity.ok(response);
    }

    // Update user password
    @PutMapping("/password")
    public ResponseEntity<UserResponseDTO> updatePassword(@Valid @RequestBody UserRequestDTO userRequestDTO) {
        UserResponseDTO response = userService.updatePassword(userRequestDTO);
        return ResponseEntity.ok(response);
    }

    // Delete user account
    @DeleteMapping
    public ResponseEntity<String> deleteUser(@RequestParam String email) {
        String response = userService.deleteUser(email);
        return ResponseEntity.ok(response);
    }
}
